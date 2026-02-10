# Diagrama UML - SUZANO
O diagrama de UML (Unified Modeling Language) é uma ferramenta amplamente usada no mercado para a modelagem abstrata de sistemas e entidades antes da implementação. Sua utilização facilita a visualização e orquestração da estrutura do banco de dados. Segundo a IBM (2021), modelos e diagramas funcionam como representações de um aplicativo real, onde o modelo oferece a visão abstrata e o diagrama a representação concreta.

Nesse sentido, foi desenvolvido um diagrama em conformidade com as principais classes e relacionamentos que foram identificados a partir dos dados fornececidos pelo parceiro. A seguir, uma representação visual do modelo estrutural junto de uma explicação técnica sobre cada componente.

![diagrama_uml](../assets/diagrama_uml.png)

## Classes

### Report
Representa a entrada bruta de dados de diferentes fontes de comunicação.

Registrando notificações enviadas por canais como 0800, câmeras de monitoramento ou satélites. Cada report é vinculado obrigatoriamente a uma Ocorrencia através do id_ocorrencia.

### Ocorrencia
A classe Ocorrencia gerencia o ciclo de vida de um incidente, desde a abertura até o encerramento.

Ela atua como um agregador de Reports e Focos, além de incluir count_reports para contagem de reports e consequentemente priorização de atendimento e o nivel de severidade da ocorrência, além do métodos calcularDistancia() para auxiliar na logística de combate.

### Foco
Define os pontos exatos de atuação do fogo dentro de uma área maior.

Permitindo classificar o tipo de incêndio (copa, rasteiro ou subterrâneo) e metrificar o tempo de combate através dos campos de timestamp.

### Recurso
Modela os ativos físicos disponíveis para combate e prevenção.

Identificando equipamentos (Aeronaves, 4x4, Caminhões Pipa) e suas capacidades técnicas, como volume de água, quantidade do recurso e área de cobertura.

### Rastreador
Funciona como o inventário geolocalizado da Suzano.

Representa as bases físicas onde os recursos ficam estacionados, mantendo uma lista de recursos_disponiveis e suas coordenadas fixas para facilitar a alocação em caso de emergência.

### Equipe
Representa a unidade operacional ativa em campo. Unificando os recursos que foram destacados de um Rastreador para o atendimento de um Foco ou Ocorrencia.

Diferente do Rastreador, a Equipe possui coordenadas móveis e uma lista de recursos_alocados especificamente para a missão atual.


IBM. Modelos e Diagramas UML. Rational Software Architect Standard Edition, versão 7.5.0. 2021. Disponível em: https://www.ibm.com/docs/pt-br/rsas/7.5.0?topic=models-uml-diagrams. Acesso em: 9 fev. 2026.