package br.com.dirceurezende.template.user.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataRefreshTokenRepository extends JpaRepository<RefreshTokenJpaEntity, String> {
}
