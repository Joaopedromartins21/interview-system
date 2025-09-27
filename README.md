# 🎯 Sistema de Entrevistas

Sistema completo para gerenciamento de entrevistas desenvolvido com **Java EE 8** e **React + TypeScript**, demonstrando habilidades técnicas em desenvolvimento full-stack, testes unitários e CI/CD.

## 📋 Visão Geral

Este projeto foi desenvolvido como demonstração de competências técnicas para entrevistas de emprego, implementando um sistema completo de gerenciamento de entrevistas com as seguintes funcionalidades:

- **Gestão de Usuários**: Candidatos, entrevistadores e administradores
- **Agendamento de Entrevistas**: Criação, edição e acompanhamento
- **Feedback e Avaliação**: Sistema de pontuação e comentários
- **Dashboard Analítico**: Estatísticas e relatórios visuais
- **API RESTful**: Backend robusto com Java EE
- **Interface Moderna**: Frontend responsivo com React e TypeScript

## 🚀 Tecnologias Utilizadas

### Backend
- **Java EE 8** - Plataforma enterprise
- **JAX-RS (Jersey)** - API REST
- **Jackson** - Serialização JSON
- **Maven** - Gerenciamento de dependências
- **JUnit 5** - Testes unitários
- **Mockito** - Mocks para testes

### Frontend
- **React 19** - Biblioteca de interface
- **TypeScript** - Tipagem estática
- **Next.js** - Framework React (estrutura preparada)
- **Tailwind CSS** - Estilização
- **Shadcn/UI** - Componentes de interface
- **Recharts** - Gráficos e visualizações
- **Vitest** - Framework de testes
- **React Testing Library** - Testes de componentes

### DevOps & CI/CD
- **GitHub Actions** - Pipeline de CI/CD
- **Dependabot** - Atualizações automáticas
- **ESLint** - Análise de código
- **Maven Surefire** - Execução de testes Java

### Servidor de Aplicação
- **Apache Tomcat** - Servidor web/aplicação
- **Wildfly** - Servidor de aplicação JEE (compatível)

## 📁 Estrutura do Projeto

```
interview-system/
├── backend/
│   └── interview-backend/          # Aplicação Java EE
│       ├── src/main/java/         # Código fonte
│       │   └── com/example/interview/
│       │       ├── config/        # Configurações JAX-RS
│       │       ├── filter/        # Filtros (CORS)
│       │       ├── model/         # Entidades de domínio
│       │       ├── resource/      # Endpoints REST
│       │       └── service/       # Lógica de negócio
│       ├── src/test/java/         # Testes unitários
│       ├── src/main/webapp/       # Recursos web
│       └── pom.xml               # Configuração Maven
├── frontend/
│   └── interview-frontend/        # Aplicação React
│       ├── src/
│       │   ├── components/       # Componentes React
│       │   │   ├── layout/      # Layout da aplicação
│       │   │   ├── pages/       # Páginas principais
│       │   │   └── ui/          # Componentes UI
│       │   ├── hooks/           # Hooks customizados
│       │   ├── services/        # Serviços de API
│       │   ├── types/           # Tipos TypeScript
│       │   └── test/            # Configuração de testes
│       ├── package.json         # Dependências Node.js
│       └── tsconfig.json        # Configuração TypeScript
├── .github/
│   ├── workflows/               # Pipelines CI/CD
│   └── dependabot.yml          # Configuração Dependabot
├── docs/                        # Documentação adicional
└── README.md                   # Este arquivo
```

## 🛠️ Como Executar Localmente

### Pré-requisitos

- **Java 11+** instalado
- **Maven 3.6+** instalado
- **Node.js 18+** instalado
- **pnpm** instalado (`npm install -g pnpm`)

### 1. Executar o Backend

```bash
# Navegar para o diretório do backend
cd backend/interview-backend

# Compilar e executar testes
mvn clean test

# Compilar o projeto
mvn clean compile

# Executar com Tomcat (desenvolvimento)
mvn tomcat7:run

# Ou gerar WAR para deploy
mvn clean package
```

O backend estará disponível em: `http://localhost:8080/interview-backend`

**Endpoints principais:**
- `GET /api/users` - Listar usuários
- `GET /api/interviews` - Listar entrevistas
- `GET /api/users/stats` - Estatísticas de usuários
- `GET /api/interviews/stats` - Estatísticas de entrevistas

### 2. Executar o Frontend

```bash
# Navegar para o diretório do frontend
cd frontend/interview-frontend

# Instalar dependências
pnpm install

# Executar em modo desenvolvimento
pnpm dev

# Ou executar com host para acesso externo
pnpm dev --host
```

O frontend estará disponível em: `http://localhost:5173`

### 3. Executar Testes

**Backend:**
```bash
cd backend/interview-backend
mvn test
```

**Frontend:**
```bash
cd frontend/interview-frontend
pnpm test
```

## 📊 Funcionalidades Implementadas

### Dashboard
- Visão geral do sistema com métricas principais
- Entrevistas de hoje e próximas entrevistas
- Ações rápidas para criação de usuários e entrevistas

### Gestão de Usuários
- Listagem com filtros por tipo (Candidato, Entrevistador, Admin)
- Criação, edição e desativação de usuários
- Validação de email único

### Gestão de Entrevistas
- Listagem com filtros por status
- Criação e edição de entrevistas
- Sistema de feedback e pontuação
- Atualização de status (Agendada → Em Andamento → Concluída)

### Estatísticas
- Gráficos de distribuição de usuários por tipo
- Gráficos de status das entrevistas
- Métricas de desempenho e scores médios
- Relatórios visuais com Recharts

## 🧪 Testes Implementados

### Backend (JUnit 5 + Mockito)
- **UserServiceTest**: 16 testes cobrindo CRUD e validações
- **InterviewServiceTest**: 16 testes cobrindo lógica de negócio
- Cobertura de cenários positivos e negativos
- Testes de validação e regras de negócio

### Frontend (Vitest + React Testing Library)
- **Layout.test.tsx**: 5 testes de componente
- Testes de renderização e interação
- Testes de navegação e estado

## 🔄 CI/CD Pipeline

O projeto inclui pipelines automatizados com GitHub Actions:

### Pipeline Principal (`ci-cd.yml`)
1. **Backend Tests**: Compilação e testes Java
2. **Frontend Tests**: Linting, testes e build React
3. **Security Scan**: Análise de vulnerabilidades
4. **Integration Tests**: Testes de integração
5. **Deploy Staging**: Deploy automático para develop
6. **Deploy Production**: Deploy automático para main

### Pipeline de Qualidade (`code-quality.yml`)
1. **Code Quality Analysis**: SonarCloud (configurável)
2. **Dependency Check**: Verificação de dependências
3. **Lint and Format**: ESLint e verificação de tipos
4. **Performance Tests**: Testes de performance (JMeter/Lighthouse)

## 🏗️ Arquitetura

### Backend (Java EE)
- **Arquitetura em Camadas**: Resource → Service → Model
- **Injeção de Dependências**: CDI (Context and Dependency Injection)
- **API RESTful**: JAX-RS com Jersey
- **Serialização JSON**: Jackson
- **CORS**: Filtro customizado para integração frontend

### Frontend (React + TypeScript)
- **Arquitetura por Componentes**: Componentes reutilizáveis
- **Gerenciamento de Estado**: Hooks customizados
- **Tipagem Forte**: TypeScript em todo o projeto
- **Design System**: Shadcn/UI + Tailwind CSS
- **Comunicação API**: Fetch API com service layer

## 📈 Próximos Passos

- [ ] Implementar autenticação JWT
- [ ] Adicionar persistência com JPA/Hibernate
- [ ] Implementar notificações em tempo real
- [ ] Adicionar upload de arquivos (CVs)
- [ ] Implementar relatórios em PDF
- [ ] Adicionar testes E2E com Cypress
- [ ] Configurar monitoramento com Prometheus
- [ ] Implementar cache com Redis

## 👨‍💻 Desenvolvedor

**João Pedro Martins**
- GitHub: [@Joaopedromartins21](https://github.com/Joaopedromartins21)
- LinkedIn: [Seu LinkedIn]
- Email: [Seu Email]

## 📄 Licença

Este projeto foi desenvolvido para fins de demonstração técnica em processos seletivos.

---

**Desenvolvido com ❤️ para demonstrar competências em Java EE, React, TypeScript e DevOps**

