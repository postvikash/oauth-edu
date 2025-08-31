package com.eduplatform.repository;

import com.eduplatform.model.ProviderAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ProviderAccountRepository extends JpaRepository<ProviderAccount, UUID> {
  Optional<ProviderAccount> findByProviderAndProviderSubject(String provider, String providerSubject);
}