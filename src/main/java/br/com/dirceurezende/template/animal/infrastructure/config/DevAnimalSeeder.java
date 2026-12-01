package br.com.dirceurezende.template.animal.infrastructure.config;

import br.com.dirceurezende.template.animal.application.port.out.AnimalRepository;
import br.com.dirceurezende.template.animal.domain.Animal;
import br.com.dirceurezende.template.animal.domain.AnimalAgeGroup;
import br.com.dirceurezende.template.animal.domain.AnimalPhoto;
import br.com.dirceurezende.template.animal.domain.AnimalSex;
import br.com.dirceurezende.template.animal.domain.AnimalSize;
import br.com.dirceurezende.template.animal.domain.AnimalSlug;
import br.com.dirceurezende.template.animal.domain.AnimalSpecies;
import br.com.dirceurezende.template.animal.domain.AnimalStatus;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Popula o catálogo inicial apenas no profile "dev" quando a tabela animals está vazia. */
@Configuration(proxyBeanMethods = false)
@Profile("dev")
class DevAnimalSeeder {

    @Bean
    ApplicationRunner seedAnimals(AnimalRepository animals, Clock clock) {
        return args -> {
            if (animals.count() > 0) {
                return;
            }
            Instant now = clock.instant();
            for (Animal animal : initialAnimals(now)) {
                animals.save(animal);
            }
        };
    }

    private static List<Animal> initialAnimals(Instant now) {
        return List.of(
                Animal.create(
                        new AnimalSlug("pipoca"),
                        "Pipoca",
                        AnimalSpecies.DOG,
                        AnimalSize.MEDIUM,
                        AnimalAgeGroup.ADULT,
                        "2 anos",
                        AnimalSex.FEMALE,
                        new BigDecimal("14.0"),
                        true, true, true, true, true,
                        List.of("Carinhosa", "Companheira", "Adora passear"),
                        "Vira-lata caramelo dócil, já anda super bem na guia e ama cochilar perto de gente.",
                        "Pipoca foi resgatada nos arredores de Guarulhos quando buscava abrigo perto de uma padaria. Chegou magrinha e tímida, mas em poucas semanas mostrou o coração gigante que tem. Hoje é a primeira a abanar o rabo quando a equipe chega ao abrigo, se dá bem com outros cães e adora passeios tranquilos no fim da tarde.",
                        "Guarulhos, SP",
                        true,
                        AnimalStatus.AVAILABLE,
                        List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/pipoca.jpg",
                                "Pipoca, cadela vira-lata caramelo de porte médio sentada na grama sob luz suave da tarde")),
                        LocalDate.parse("2026-06-14"),
                        now),
                Animal.create(
                        new AnimalSlug("pacoca"),
                        "Paçoca",
                        AnimalSpecies.DOG,
                        AnimalSize.MEDIUM,
                        AnimalAgeGroup.PUPPY,
                        "6 meses",
                        AnimalSex.MALE,
                        new BigDecimal("8.5"),
                        true, true, true, true, true,
                        List.of("Brincalhão", "Curioso", "Aprende rápido"),
                        "Filhotão orelhudo cheio de energia boa, ideal para famílias que gostam de brincar.",
                        "Paçoca e seus irmãos foram encontrados em uma caixa próxima à estrada em Ferraz de Vasconcelos. Ele cresceu forte no abrigo, tomou todas as doses da vacina e já foi castrado. É muito curioso, aprende comandos básicos com petisco e transforma qualquer quintal em festa.",
                        "Ferraz de Vasconcelos, SP",
                        true,
                        AnimalStatus.AVAILABLE,
                        List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/pacoca.jpg",
                                "Paçoca, filhote macho de pelagem bege clara com orelhas grandes olhando curioso em um pátio ensolarado")),
                        LocalDate.parse("2026-08-20"),
                        now),
                Animal.create(
                        new AnimalSlug("guto"),
                        "Guto",
                        AnimalSpecies.CAT,
                        AnimalSize.SMALL,
                        AnimalAgeGroup.ADULT,
                        "3 anos",
                        AnimalSex.MALE,
                        new BigDecimal("4.6"),
                        true, true, true, true, true,
                        List.of("Calmo", "Ronronador", "Caseiro"),
                        "Gato frajola tranquilo que adora sol na janela, sachê no fim do dia e colo sem pressa.",
                        "Guto viveu meses em um estacionamento até uma moradora pedir ajuda à Casa do Vira-Lata. Testado negativo para FIV e FeLV, ele se adaptou rápido à vida dentro de casa, usa a caixa de areia direitinho e é o companheiro perfeito para quem trabalha em home office.",
                        "Guarulhos, SP",
                        true,
                        AnimalStatus.AVAILABLE,
                        List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/guto.jpg",
                                "Guto, gato frajola preto e branco de olhos esverdeados descansando em um banco de madeira ao sol")),
                        LocalDate.parse("2026-05-02"),
                        now),
                Animal.create(
                        new AnimalSlug("amora"),
                        "Amora",
                        AnimalSpecies.DOG,
                        AnimalSize.MEDIUM,
                        AnimalAgeGroup.SENIOR,
                        "8 anos",
                        AnimalSex.FEMALE,
                        new BigDecimal("16.0"),
                        true, true, true, true, true,
                        List.of("Serena", "Grata", "Companheira de sofá"),
                        "Senhorinha rajada de olhar manso que só quer uma caminha macia e passeios curtos.",
                        "Amora passou anos nas ruas até chegar ao abrigo com cansaço extremo e dermatite já completamente tratada. Aos 8 anos, está com exames em dia e tem a doçura típica de quem sabe valorizar cada carinho. Ideal para apartamentos tranquilos ou casas com rotina serena.",
                        "Guarulhos, SP",
                        true,
                        AnimalStatus.AVAILABLE,
                        List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/amora.jpg",
                                "Amora, cadela idosa rajada com focinho levemente grisalho descansando em uma almofada na varanda")),
                        LocalDate.parse("2026-03-11"),
                        now),
                Animal.create(
                        new AnimalSlug("neguinho"),
                        "Neguinho",
                        AnimalSpecies.DOG,
                        AnimalSize.MEDIUM,
                        AnimalAgeGroup.ADULT,
                        "4 anos",
                        AnimalSex.MALE,
                        new BigDecimal("17.0"),
                        true, true, true, true, true,
                        List.of("Alegre", "Leal", "Sociável"),
                        "Pretinho de gravatinha branca no peito, sorriso aberto e paixão por bolinhas.",
                        "Cães pretos costumam esperar mais tempo para serem notados nas feirinhas, mas quem conhece o Neguinho se apaixona na hora. Resgatado após um atropelamento leve do qual se recuperou 100%, ele esbanja saúde, obediência e alegria.",
                        "Ferraz de Vasconcelos, SP",
                        false,
                        AnimalStatus.AVAILABLE,
                        List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/neguinho.jpg",
                                "Neguinho, cachorro macho adulto preto com pequena mancha branca no peito sorrindo no gramado")),
                        LocalDate.parse("2026-04-18"),
                        now),
                Animal.create(
                        new AnimalSlug("tangerina"),
                        "Tangerina",
                        AnimalSpecies.CAT,
                        AnimalSize.SMALL,
                        AnimalAgeGroup.ADULT,
                        "1 ano e 6 meses",
                        AnimalSex.FEMALE,
                        new BigDecimal("3.8"),
                        true, true, true, true, false,
                        List.of("Afetuosa", "Conversadeira", "Curiosa"),
                        "Gatinha laranja super falante que adora acompanhar cada passo pela casa.",
                        "Tangerina foi resgatada ainda jovem de um telhado onde ficou presa na chuva. Hoje está castrada, vacinada e pronta para ser a rainha da casa — ela prefere ser filha única felina para receber toda a atenção da família.",
                        "Guarulhos, SP",
                        false,
                        AnimalStatus.AVAILABLE,
                        List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/tangerina.jpg",
                                "Tangerina, gata laranja tigrada jovem enrolada confortavelmente em uma manta bege à luz da janela")),
                        LocalDate.parse("2026-07-09"),
                        now),
                Animal.create(
                        new AnimalSlug("thor"),
                        "Thor",
                        AnimalSpecies.DOG,
                        AnimalSize.LARGE,
                        AnimalAgeGroup.ADULT,
                        "3 anos",
                        AnimalSex.MALE,
                        new BigDecimal("26.0"),
                        true, true, true, true, true,
                        List.of("Atlético", "Protetor gentil", "Brincalhão"),
                        "Grandão manchado que se acha filhote de colo e ama caminhadas longas no parque.",
                        "Thor chegou ao abrigo depois que sua antiga família se mudou e o deixou para trás. Apesar do susto, manteve a confiança nas pessoas. Adora correr atrás de corda, é muito educado e combina muito com tutores ativos ou casas com quintal seguro.",
                        "Ferraz de Vasconcelos, SP",
                        false,
                        AnimalStatus.AVAILABLE,
                        List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/thor.jpg",
                                "Thor, cachorro vira-lata de porte grande branco com manchas marrons sorrindo em um quintal ensolarado")),
                        LocalDate.parse("2026-05-29"),
                        now),
                Animal.create(
                        new AnimalSlug("belinha"),
                        "Belinha",
                        AnimalSpecies.DOG,
                        AnimalSize.SMALL,
                        AnimalAgeGroup.ADULT,
                        "3 anos",
                        AnimalSex.FEMALE,
                        new BigDecimal("7.2"),
                        true, true, true, true, true,
                        List.of("Meiga", "Espertinha", "Ótima para apartamento"),
                        "Clássica \"fiapo de manga\" de porte pequeno, pelagem creme e coração grudado no tutor.",
                        "Belinha foi encontrada vagando perto de um terminal de ônibus em Guarulhos, cheia de nós no pelo. Depois de um banho caprichado, vacinas e castração, revelou-se uma companheira leve, silenciosa e super adaptável a apartamentos.",
                        "Guarulhos, SP",
                        false,
                        AnimalStatus.AVAILABLE,
                        List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/belinha.jpg",
                                "Belinha, cadela pequena de pelo creme arrepiado estilo fiapo de manga sentada em degrau ensolarado")),
                        LocalDate.parse("2026-08-03"),
                        now),
                Animal.create(
                        new AnimalSlug("mel"),
                        "Mel",
                        AnimalSpecies.CAT,
                        AnimalSize.SMALL,
                        AnimalAgeGroup.SENIOR,
                        "7 anos",
                        AnimalSex.FEMALE,
                        new BigDecimal("4.1"),
                        true, true, true, false, true,
                        List.of("Delicada", "Observadora", "Carinhosa no tempo dela"),
                        "Gatinha tricolor tranquila, adora cantinhos silenciosos e cochilos perto de plantas seguras.",
                        "Mel perdeu sua tutora idosa e chegou à Casa do Vira-Lata bastante assustada. Com paciência e respeito ao seu ritmo, voltou a pedir cafuné atrás das orelhas. Procura um lar calmo, com janelas teladas e gente paciente.",
                        "Guarulhos, SP",
                        false,
                        AnimalStatus.AVAILABLE,
                        List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/mel.jpg",
                                "Mel, gata tricolor branca, laranja e preta descansando perto de vasos de plantas em uma janela iluminada")),
                        LocalDate.parse("2026-06-27"),
                        now),
                Animal.create(
                        new AnimalSlug("chico"),
                        "Chico",
                        AnimalSpecies.CAT,
                        AnimalSize.SMALL,
                        AnimalAgeGroup.PUPPY,
                        "5 meses",
                        AnimalSex.MALE,
                        new BigDecimal("2.4"),
                        false, true, true, true, true,
                        List.of("Sapeca", "Sociável", "Dorme no colo"),
                        "Filhotinho tigrado cinza com bigodes atentos e bateria infinita para bolinhas de papel.",
                        "Chico foi resgatado de um bueiro ainda recém-nascido e alimentado na mamadeira por uma voluntária da ONG. Hoje come ração seca, é super sociável com outros gatos e tem castração garantida pela ONG ao completar 6 meses.",
                        "Ferraz de Vasconcelos, SP",
                        false,
                        AnimalStatus.AVAILABLE,
                        List.of(new AnimalPhoto(UUID.randomUUID(), null, "/images/pets/chico.jpg",
                                "Chico, filhote de gato tigrado cinza com olhos grandes e curiosos sobre um tapete de palha natural")),
                        LocalDate.parse("2026-09-12"),
                        now));
    }
}
