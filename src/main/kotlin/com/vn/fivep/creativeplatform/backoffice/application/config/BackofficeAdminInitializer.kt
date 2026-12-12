package com.vn.fivep.creativeplatform.backoffice.application.config

import com.vn.fivep.creativeplatform.backoffice.application.service.BackofficeAccountService
import com.vn.fivep.creativeplatform.backoffice.application.service.CreateBackofficeAccountCommand
import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeRole
import com.vn.fivep.creativeplatform.backoffice.domain.repository.BackofficeAccountRepository
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

@Component
class BackofficeAdminInitializer(
    private val accountService: BackofficeAccountService,
    private val accountRepository: BackofficeAccountRepository,
    @Value("\${backoffice.admin.full-name:}") private val fullName: String?,
    @Value("\${backoffice.admin.email:}") private val email: String?,
    @Value("\${backoffice.admin.password:}") private val password: String?
) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments?) = runBlocking {
        initializeAdminIfNeeded()
    }

    private suspend fun initializeAdminIfNeeded() {
        val normalizedFullName = fullName?.trim().orEmpty()
        val normalizedEmail = email?.trim()?.lowercase().orEmpty()
        val adminPassword = password?.trim().orEmpty()

        if (normalizedFullName.isBlank() || normalizedEmail.isBlank() || adminPassword.isBlank()) {
            log.warn("Backoffice admin initialization skipped: full name, email or password missing")
            return
        }

        if (accountRepository.findAll().any { it.role == BackofficeRole.ADMIN }) {
            log.debug("At least one backoffice admin already exists - skipping initialization")
            return
        }

        val created = accountService.createAccount(
            CreateBackofficeAccountCommand(
                fullName = normalizedFullName,
                email = normalizedEmail,
                password = adminPassword,
                role = BackofficeRole.ADMIN
            )
        )
        log.info("Created default backoffice admin account '{}'", created.username)
    }
}
