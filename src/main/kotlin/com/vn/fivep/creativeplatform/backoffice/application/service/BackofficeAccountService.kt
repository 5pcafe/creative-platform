package com.vn.fivep.creativeplatform.backoffice.application.service

import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeAccount
import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeAccountStatus
import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeRole
import com.vn.fivep.creativeplatform.backoffice.domain.repository.BackofficeAccountRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.text.Normalizer
import java.util.UUID

data class CreateBackofficeAccountCommand(
    val fullName: String,
    val email: String,
    val password: String,
    val role: BackofficeRole
)

data class UpdateBackofficeAccountCommand(
    val fullName: String,
    val email: String,
    val password: String?,
    val role: BackofficeRole,
    val status: BackofficeAccountStatus
)

@Service
class BackofficeAccountService(
    private val repository: BackofficeAccountRepository,
    private val passwordEncoder: PasswordEncoder
) {

    suspend fun listAccounts(): List<BackofficeAccount> = repository.findAll()

    suspend fun getAccount(id: UUID): BackofficeAccount? = repository.findById(id)

    suspend fun createAccount(command: CreateBackofficeAccountCommand): BackofficeAccount {
        val fullName = command.fullName.trim()
        val email = command.email.trim().lowercase()
        require(fullName.isNotBlank()) { "Full name is required" }
        require(email.isNotBlank()) { "Email is required" }
        require(command.password.isNotBlank()) { "Password is required" }

        ensureUniqueEmail(email, null)

        val username = generateUniqueUsername(fullName)

        val account = BackofficeAccount(
            username = username,
            fullName = fullName,
            email = email,
            passwordHash = checkNotNull(passwordEncoder.encode(command.password)) { "Password encoder returned null" },
            role = command.role,
            status = BackofficeAccountStatus.ACTIVE
        )
        return repository.save(account)
    }

    suspend fun updateAccount(id: UUID, command: UpdateBackofficeAccountCommand): BackofficeAccount {
        val existing = repository.findById(id) ?: error("Backoffice account not found")
        val fullName = command.fullName.trim()
        val email = command.email.trim().lowercase()
        require(fullName.isNotBlank()) { "Full name is required" }
        require(email.isNotBlank()) { "Email is required" }

        ensureUniqueEmail(email, existing.id)

        val passwordHash = command.password
            ?.takeIf { it.isNotBlank() }
            ?.let(passwordEncoder::encode)
            ?: existing.passwordHash

        val updated = existing.copy(
            fullName = fullName,
            email = email,
            passwordHash = passwordHash,
            role = command.role,
            status = command.status
        )
        return repository.save(updated)
    }

    private suspend fun ensureUniqueEmail(email: String, excludeId: UUID?) {
        repository.findByEmail(email)?.let {
            if (it.id != excludeId) error("Email already in use")
        }
    }

    private suspend fun generateUniqueUsername(fullName: String): String {
        val base = deriveUsername(fullName)
        var candidate = base
        var suffix = 1
        while (repository.findByUsername(candidate) != null) {
            candidate = "$base$suffix"
            suffix++
        }
        return candidate
    }

    private fun deriveUsername(fullName: String): String {
        val normalized = Normalizer.normalize(fullName.lowercase().trim(), Normalizer.Form.NFD)
            .replace(DIACRITICS_REGEX, "")
            .replace(NON_ALNUM_REGEX, " ")
            .trim()
        val parts = normalized.split("\\s+".toRegex()).filter { it.isNotBlank() }
        if (parts.isEmpty()) return "admin"
        val last = parts.last()
        val initials = parts.dropLast(1).joinToString("") { it.first().toString() }
        val base = (last + initials).ifBlank { "admin" }
        return base.take(USERNAME_MAX_LENGTH)
    }

    companion object {
        private val DIACRITICS_REGEX = "\\p{InCombiningDiacriticalMarks}+".toRegex()
        private val NON_ALNUM_REGEX = "[^a-z0-9\\s]".toRegex()
        private const val USERNAME_MAX_LENGTH = 32
    }
}
