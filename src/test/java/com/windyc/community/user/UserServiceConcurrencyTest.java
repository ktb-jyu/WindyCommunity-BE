package com.windyc.community.user;

import com.windyc.community.user.dto.AvailabilityResponse;
import com.windyc.community.user.dto.EmailAvailabilityRequest;
import com.windyc.community.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest // 캐시 인프라(CacheConfig, CacheHelper)를 실제로 구동하기 위해 통합 테스트로 진행
class UserServiceConcurrencyTest {

    @Autowired
    private UserService userService;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void cleanCache() {
        // 테스트 실행 전 캐시 비우기
        cacheManager.getCache("emailReservation").clear();
    }

    @Test
    @DisplayName("동시성 검증: 100개의 스레드가 동시에 동일한 이메일로 중복 확인 및 선점을 시도하면, 단 1개만 성공해야 한다.")
    void email_reservation_concurrency_test() throws InterruptedException {
        // given
        int threadCount = 100;

        // 100개의 스레드를 동시에 실행할 스레드 풀 생성
        ExecutorService executorService = Executors.newFixedThreadPool(32);

        // 모든 스레드의 작업이 끝날 때까지 메인 스레드가 대기하기 위한 래치
        CountDownLatch finishLatch = new CountDownLatch(threadCount);

        EmailAvailabilityRequest request = new EmailAvailabilityRequest();
        request.setEmail("concurrent@example.com");

        // 성공 횟수와 실패 횟수를 안전하게 카운트하기 위한 원자적 변수
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger failCount = new AtomicInteger();

        // when
        for (int i = 0; i < threadCount; i++) {

            executorService.submit(() -> {

                // 실제 동시 요청 실행
                AvailabilityResponse response = userService.checkAndReserveEmail(request);

                if (response.isAvailability()) {
                    successCount.incrementAndGet(); // 이용 가능(선점 성공) 시 카운트 증가
                } else {
                    failCount.incrementAndGet();    // 선점 실패 시 카운트 증가
                }

                finishLatch.countDown(); // 작업 끝남 고지

            });
        }

        finishLatch.await(); // 모든 스레드의 비즈니스 로직이 완전히 종료될 때까지 대기
        executorService.shutdown();

        // then
        System.out.println("=== 동시성 테스트 결과 ===");
        System.out.println("선점 성공 횟수: " + successCount.get());
        System.out.println("선점 실패 횟수: " + failCount.get());

        // 아무리 많은 요청이 동시에 와도 putIfAbsent 원자적 연산에 의해 성공은 무조건 딱 1번만 보장
        assertThat(successCount.get()).isEqualTo(1);
        assertThat(failCount.get()).isEqualTo(threadCount - 1);
    }
}