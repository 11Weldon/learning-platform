package ru.learn.platform.integration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Тесты намеренно не @Transactional: так проверяется реальное поведение после закрытия сессии. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestData.class)
abstract class AbstractIntegrationTest {

    @Autowired
    protected TestData data;
}
