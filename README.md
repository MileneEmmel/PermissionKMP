# App Multiplataforma com Geolocalização em KMP

Este projeto é um aplicativo funcional para Android e iOS desenvolvido com **Kotlin Multiplatform (KMP)** e **Compose Multiplatform**. O objetivo principal é demonstrar o compartilhamento de lógica de negócio e a integração de APIs nativas de geolocalização.

Alunos: Milene Emmel Rovedder e Daniel Henrique da Silva

## Funcionalidades

- **Verificação de Permissões**: Fluxo amigável para solicitação de acesso à localização no Android e iOS.
- **Dashboard de Coordenadas**: Exibição em tempo real da Latitude e Longitude do usuário.
- **Interface Compartilhada**: 100% da UI desenvolvida com Compose Multiplatform.

## Tecnologias e Bibliotecas

- **Kotlin Multiplatform (KMP)**: Para compartilhamento de código entre plataformas.
- **Compose Multiplatform**: UI declarativa compartilhada.
- **MOKO Geo**: Biblioteca para captura de geolocalização.
- **MOKO Permissions**: Gestão de permissões nativas de forma unificada.
- **Koin**: Injeção de dependência.
- **Kotlin Coroutines & Flow**: Gerenciamento de processos assíncronos e fluxo de dados em tempo real.

## Estrutura do Projeto

O projeto segue os princípios de **Clean Code** e separação de responsabilidades:

- **UI (Presentation)**: Localizada em `commonMain/App.kt`, utiliza ViewModels compartilhados para observar o estado da localização.
- **Domain/Business Logic**: `LocationViewModel` gerencia o estado da permissão e inicia o rastreamento.
- **Data/Service**: `LocationService` abstrai o uso da biblioteca MOKO Geo, fornecendo um `Flow` de coordenadas.
- **DI (Dependency Injection)**: `AppModule.kt` configura as dependências via Koin.

## Decisões Técnicas

1.  **Escolha da Biblioteca MOKO Geo**: Optou-se pela MOKO Geo por ser uma das soluções mais maduras e estáveis para KMP que suporta o rastreamento de localização de forma reativa com `Flow`.
2.  **Compose Multiplatform para UI**: Para maximizar o compartilhamento de código (100% da UI), garantindo consistência visual e facilidade de manutenção em ambas as plataformas.
3.  **Tratamento de Permissões**: Utilizamos o MOKO Permissions para lidar com as peculiaridades do Android (Manifest e tempo de execução) e iOS (Info.plist) através de uma interface comum.
4.  **Arquitetura reativa**: O uso de `StateFlow` permite que a UI reaja instantaneamente a mudanças de coordenadas ou status de permissão.

## Dificuldades Encontradas

- **Configuração de Permissões no iOS**: A necessidade de vincular o `PermissionsController` ao ciclo de vida da UI nativa ou via `BindEffect` no Compose.
- **Sincronização do Gradle**: Ajustes finos nas versões das bibliotecas MOKO para garantir compatibilidade com as versões mais recentes do Kotlin e Compose Multiplatform.
- **Provedores de Localização**: Diferenciar o comportamento de GPS e redes em ambientes de simulação (emuladores).

## Como Executar

### Android
- Execute via Android Studio usando a configuração `androidApp`.

### iOS
- Certifique-se de ter o Xcode instalado.
- Abra a pasta `iosApp` no Xcode ou execute diretamente pelo Android Studio se o plugin KMP estiver configurado.
- Adicione as chaves `NSLocationWhenInUseUsageDescription` e `NSLocationAlwaysUsageDescription` no `Info.plist` (já configurado neste repositório).

---
Projeto desenvolvido para fins acadêmicos.
