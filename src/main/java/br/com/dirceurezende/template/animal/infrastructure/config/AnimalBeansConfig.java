package br.com.dirceurezende.template.animal.infrastructure.config;

import br.com.dirceurezende.template.animal.application.port.in.ChangeAnimalStatusUseCase;
import br.com.dirceurezende.template.animal.application.port.in.CreateAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.in.DeleteAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.in.GetAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.in.ListAdminAnimalsUseCase;
import br.com.dirceurezende.template.animal.application.port.in.ListFeaturedAnimalsUseCase;
import br.com.dirceurezende.template.animal.application.port.in.ListPublicAnimalsUseCase;
import br.com.dirceurezende.template.animal.application.port.in.PresignAnimalPhotoUseCase;
import br.com.dirceurezende.template.animal.application.port.in.ToggleAnimalFeaturedUseCase;
import br.com.dirceurezende.template.animal.application.port.in.UpdateAnimalUseCase;
import br.com.dirceurezende.template.animal.application.port.out.AnimalPhotoStorage;
import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.application.usecase.ChangeAnimalStatusUseCaseImpl;
import br.com.dirceurezende.template.animal.application.usecase.CreateAnimalUseCaseImpl;
import br.com.dirceurezende.template.animal.application.usecase.DeleteAnimalUseCaseImpl;
import br.com.dirceurezende.template.animal.application.usecase.GetAnimalUseCaseImpl;
import br.com.dirceurezende.template.animal.application.usecase.ListAdminAnimalsUseCaseImpl;
import br.com.dirceurezende.template.animal.application.usecase.ListFeaturedAnimalsUseCaseImpl;
import br.com.dirceurezende.template.animal.application.usecase.ListPublicAnimalsUseCaseImpl;
import br.com.dirceurezende.template.animal.application.usecase.PresignAnimalPhotoUseCaseImpl;
import br.com.dirceurezende.template.animal.application.usecase.ToggleAnimalFeaturedUseCaseImpl;
import br.com.dirceurezende.template.animal.application.usecase.UpdateAnimalUseCaseImpl;
import br.com.dirceurezende.template.animal.infrastructure.adapter.out.storage.StorageProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.util.Objects;

/**
 * Único lugar onde o módulo animal/application encontra o Spring.
 */
@Configuration(proxyBeanMethods = false)
class AnimalBeansConfig {

    @Bean
    ListPublicAnimalsUseCase listPublicAnimalsUseCase(AnimalRepository repository, PlatformTransactionManager txManager) {
        var useCase = new ListPublicAnimalsUseCaseImpl(repository);
        var tx = readOnly(txManager);
        return (filter, page, size) -> Objects.requireNonNull(tx.execute(_ -> useCase.list(filter, page, size)));
    }

    @Bean
    ListFeaturedAnimalsUseCase listFeaturedAnimalsUseCase(AnimalRepository repository, PlatformTransactionManager txManager) {
        var useCase = new ListFeaturedAnimalsUseCaseImpl(repository);
        var tx = readOnly(txManager);
        return limit -> Objects.requireNonNull(tx.execute(_ -> useCase.listFeatured(limit)));
    }

    @Bean
    GetAnimalUseCase getAnimalUseCase(AnimalRepository repository, PlatformTransactionManager txManager) {
        var useCase = new GetAnimalUseCaseImpl(repository);
        var tx = readOnly(txManager);
        return idOrSlug -> Objects.requireNonNull(tx.execute(_ -> useCase.byIdOrSlug(idOrSlug)));
    }

    @Bean
    ListAdminAnimalsUseCase listAdminAnimalsUseCase(AnimalRepository repository, PlatformTransactionManager txManager) {
        var useCase = new ListAdminAnimalsUseCaseImpl(repository);
        var tx = readOnly(txManager);
        return (filter, page, size) -> Objects.requireNonNull(tx.execute(_ -> useCase.list(filter, page, size)));
    }

    @Bean
    CreateAnimalUseCase createAnimalUseCase(AnimalRepository repository, AnimalPhotoStorage storage,
                                            Clock clock, PlatformTransactionManager txManager) {
        var useCase = new CreateAnimalUseCaseImpl(repository, storage, clock);
        var tx = new TransactionTemplate(txManager);
        return command -> Objects.requireNonNull(tx.execute(_ -> useCase.create(command)));
    }

    @Bean
    UpdateAnimalUseCase updateAnimalUseCase(AnimalRepository repository, AnimalPhotoStorage storage,
                                            Clock clock, PlatformTransactionManager txManager) {
        var useCase = new UpdateAnimalUseCaseImpl(repository, storage, clock);
        var tx = new TransactionTemplate(txManager);
        return command -> Objects.requireNonNull(tx.execute(_ -> useCase.update(command)));
    }

    @Bean
    ChangeAnimalStatusUseCase changeAnimalStatusUseCase(AnimalRepository repository, Clock clock,
                                                        PlatformTransactionManager txManager) {
        var useCase = new ChangeAnimalStatusUseCaseImpl(repository, clock);
        var tx = new TransactionTemplate(txManager);
        return (id, status) -> Objects.requireNonNull(tx.execute(_ -> useCase.changeStatus(id, status)));
    }

    @Bean
    ToggleAnimalFeaturedUseCase toggleAnimalFeaturedUseCase(AnimalRepository repository, Clock clock,
                                                            PlatformTransactionManager txManager) {
        var useCase = new ToggleAnimalFeaturedUseCaseImpl(repository, clock);
        var tx = new TransactionTemplate(txManager);
        return (id, featured) -> Objects.requireNonNull(tx.execute(_ -> useCase.setFeatured(id, featured)));
    }

    @Bean
    DeleteAnimalUseCase deleteAnimalUseCase(AnimalRepository repository, AnimalPhotoStorage storage,
                                            PlatformTransactionManager txManager) {
        var useCase = new DeleteAnimalUseCaseImpl(repository, storage);
        var tx = new TransactionTemplate(txManager);
        return id -> Boolean.TRUE.equals(tx.execute(_ -> useCase.delete(id)));
    }

    @Bean
    PresignAnimalPhotoUseCase presignAnimalPhotoUseCase(AnimalPhotoStorage storage, StorageProperties props) {
        return new PresignAnimalPhotoUseCaseImpl(storage, props.maxFileSizeBytes());
    }

    private static TransactionTemplate readOnly(PlatformTransactionManager txManager) {
        var tx = new TransactionTemplate(txManager);
        tx.setReadOnly(true);
        return tx;
    }
}
