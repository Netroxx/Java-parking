# Java Parking Pro

Sistema completo de gestão inteligente de estacionamento desenvolvido em **Java 17 (Swing + MVC)**, com interface moderna em painel lateral (sidebar), dashboard executivo em tempo real, gráficos nativos em Java2D, controle de reservas, vagas para veículos elétricos (EV), planos mensalistas, tarifas dinâmicas e exportação de relatórios em CSV.

---

## Principais Funcionalidades e Interfaces

### 1. Painel Executivo (Dashboard)
- **KPIs em tempo real:** vagas ocupadas, vagas livres, reservas ativas e receita acumulada.
- **Barra de ocupação global** com alertas visuais de lotação.
- **Gráficos nativos (Java2D):** ocupação por categoria de vaga e faturamento por tipo de vaga.
- **Tabela de veículos estacionados no momento**, exibindo horário de entrada e valor estimado atualizado.

### 2. Mapa Interativo de Vagas
- Visualização em grade colorida por categoria: **VIP**, **Elétrico (EV)**, **Idoso**, **PCD**, **Regular**, **Reservada** e **Ocupada**.
- **Busca rápida por placa** para localizar instantaneamente onde um veículo está estacionado.
- Preenchimento rápido de cliente/veículo com 1 clique na tabela lateral e botão **Usar Data/Hora Atual**.
- Ações diretas de **Ocupar**, **Reservar** e **Liberar & Emitir Recibo**.
- Validações automáticas: impede estacionar o mesmo veículo em duas vagas simultaneamente, impede saída anterior à entrada e respeita reservas ativas.

### 3. Clientes & Veículos (Interface Unificada)
- Cadastro de clientes com **Nome**, **Telefone**, **E-mail** e **Perfil/Plano** (`NORMAL`, `VIP`, `IDOSO`, `PCD`, `MENSALISTA`) ou cadastro rápido de **Cliente Avulso**.
- Cadastro de veículos com **Placa**, **Modelo**, **Cor** e **Categoria** (`Carro`, `Moto`, `SUV / Utilitário`, `Elétrico (EV)`).
- Pesquisa em tempo real por nome, ID, perfil ou placa, além de remoção segura (bloqueia remoção se houver veículo estacionado).

### 4. Reservas de Vagas
- Agendamento antecipado de vagas livres com horário previsto e observações.
- **Check-in direto** da reserva para ocupação imediata da vaga ou **cancelamento** com liberação automática.

### 5. Histórico & Exportação
- Filtros combinados por **ID do Cliente**, **Placa** e **Intervalo de Datas**.
- Totalizador automático de estadias e receita do período filtrado.
- **Exportação para CSV** pronta para planilhas.

### 6. Financeiro & Relatórios
- Indicadores de **Receita Total**, **Receita de Hoje**, **Ticket Médio**, **Receita Mensal** e **Média Mensal**.
- **Ranking de Clientes** por faturamento e número de estadias.
- Gráfico de faturamento por categoria de vaga e **exportação de relatório financeiro em CSV**.

### 7. Configurações & Tarifas Dinâmicas
- Redimensionamento do estacionamento (4x4 até 20x20).
- Personalização da tabela de preços: **valor da fração de 15 min**, **teto diário máximo**, **carência gratuita em minutos**, **taxa de recarga elétrica (EV)** e **valor do plano mensalista**.
- Persistência em arquivo local (`parkdao.txt`) e carregamento de dados de demonstração.

---

## Regras de Negócio e Tarifação

| Categoria / Perfil | Regra Aplicada |
|---|---|
| **Regular** | Tarifa base por fração de 15 minutos (padrão R$ 4,00) |
| **VIP** | Acréscimo de +20% (vaga coberta e próxima ao portão) |
| **Elétrico (EV)** | Acréscimo de +10% + taxa fixa de recarga rápida |
| **Idoso** | Desconto de 15% |
| **PCD** | Desconto de 13% com espaço extra |
| **Mensalista Ativo** | Isenção de cobrança por estadia avulsa |
| **Carência Gratuita** | Isenção total se permanecer dentro do tempo configurado |
| **Teto Diário** | Valor máximo configurável (padrão R$ 50,00) |

---

## Como Compilar e Executar

Requisitos: **JDK 17+**

```bash
# A partir da raiz do projeto
javac -encoding UTF-8 -d codigo/bin codigo/src/model/*.java codigo/src/db/*.java codigo/src/dao/*.java codigo/src/view/*.java codigo/src/controller/*.java codigo/src/main/Main.java

# Executar a aplicação
java -cp codigo/bin main.Main
```

---

## Autor

* **Pedro Marçal Ballesteros** — [@Netroxx](https://github.com/Netroxx)
