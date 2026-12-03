package br.com.gconta.crm

import br.com.gconta.crm.data.repository.TenantPathResolver
import org.junit.Assert.assertEquals
import org.junit.Test

class TenantPathResolverTest {

    @Test
    fun rootPath_usesOfficeWhenOfficeIdPresent() {
        assertEquals("offices/gconta_df_01", TenantPathResolver.rootPath("uid_alice", "gconta_df_01"))
        assertEquals(
            "offices/gconta_df_01/clients",
            TenantPathResolver.collectionPath("uid_alice", "clients", "gconta_df_01")
        )
        assertEquals(
            "offices/gconta_df_01/clients/cli_9",
            TenantPathResolver.documentPath("uid_alice", "clients", "cli_9", "gconta_df_01")
        )
    }

    @Test
    fun rootPath_fallsBackToLegacyUserScopeWhenOfficeIdBlank() {
        assertEquals("users/uid_alice", TenantPathResolver.rootPath("uid_alice", ""))
        assertEquals("users/uid_alice", TenantPathResolver.rootPath("uid_alice", "   "))
        assertEquals(
            "users/uid_alice/tax_deadlines/td_1",
            TenantPathResolver.documentPath("uid_alice", "tax_deadlines", "td_1", "")
        )
    }
}
