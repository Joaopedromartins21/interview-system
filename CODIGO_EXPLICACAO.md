# 📚 Explicação Detalhada do Código

Este documento explica cada seção do código do Sistema de Entrevistas, detalhando a arquitetura, padrões utilizados e decisões técnicas.

## 🏗️ Arquitetura Geral

O sistema segue uma arquitetura **full-stack** com separação clara entre backend e frontend:

- **Backend**: API RESTful em Java EE 8 seguindo padrão MVC
- **Frontend**: SPA (Single Page Application) em React com TypeScript
- **Comunicação**: HTTP/JSON entre as camadas
- **Testes**: Unitários e de integração em ambas as camadas

---

## 🔧 Backend - Java EE

### 1. Estrutura de Pacotes

```
com.example.interview/
├── config/     # Configurações da aplicação
├── filter/     # Filtros HTTP (CORS, autenticação)
├── model/      # Entidades de domínio
├── resource/   # Controllers REST (JAX-RS)
└── service/    # Lógica de negócio
```

### 2. Configuração JAX-RS (`ApplicationConfig.java`)

```java
@ApplicationPath("/api")
public class ApplicationConfig extends Application {
    // Configuração base para endpoints REST
}
```

**Explicação:**
- Define o path base `/api` para todos os endpoints REST
- Herda de `Application` do JAX-RS
- Permite configurações globais da API

### 3. Filtro CORS (`CorsFilter.java`)

```java
@Provider
@PreMatching
public class CorsFilter implements ContainerRequestFilter, ContainerResponseFilter
```

**Explicação:**
- **@Provider**: Registra como provedor JAX-RS
- **@PreMatching**: Executa antes do matching de recursos
- **Função**: Permite requisições cross-origin do frontend
- **Headers configurados**: Access-Control-Allow-Origin, Methods, Headers

### 4. Modelos de Domínio

#### User.java
```java
public class User {
    private Long id;
    private String name;
    private String email;
    private UserRole role;
    private boolean active;
    private LocalDateTime createdAt;
}
```

**Explicação:**
- **POJO**: Plain Old Java Object sem dependências de framework
- **Encapsulamento**: Campos privados com getters/setters
- **Tipos modernos**: LocalDateTime para datas
- **Enum**: UserRole para tipagem forte

#### Interview.java
```java
public class Interview {
    private Long id;
    private String title;
    private String description;
    private Long candidateId;
    private Long interviewerId;
    private LocalDateTime scheduledDate;
    private InterviewStatus status;
    private String feedback;
    private Integer score;
}
```

**Explicação:**
- **Relacionamentos**: IDs para candidato e entrevistador (simulando FK)
- **Status**: Enum para controle de estado
- **Auditoria**: Campos de criação e atualização
- **Flexibilidade**: Campos opcionais (feedback, score)

### 5. Camada de Serviço

#### UserService.java
```java
@Stateless
public class UserService {
    private static final Map<Long, User> users = new ConcurrentHashMap<>();
    private static final AtomicLong idGenerator = new AtomicLong(1);
}
```

**Explicação:**
- **@Stateless**: EJB sem estado para thread-safety
- **ConcurrentHashMap**: Armazenamento thread-safe em memória
- **AtomicLong**: Gerador de ID thread-safe
- **Métodos CRUD**: Create, Read, Update, Delete completos

**Principais métodos:**
- `save()`: Criação com validações
- `findById()`: Busca por ID com Optional
- `findByEmail()`: Busca única por email
- `findByRole()`: Filtro por tipo de usuário
- `deactivate()`: Soft delete

#### InterviewService.java
```java
@Stateless
public class InterviewService {
    // Lógica de negócio para entrevistas
    public List<Interview> findUpcomingInterviews() {
        return interviews.values().stream()
            .filter(i -> i.getStatus() == InterviewStatus.SCHEDULED)
            .filter(i -> i.getScheduledDate().isAfter(LocalDateTime.now()))
            .filter(i -> i.getScheduledDate().isBefore(LocalDateTime.now().plusDays(7)))
            .collect(Collectors.toList());
    }
}
```

**Explicação:**
- **Stream API**: Uso moderno de Java 8+
- **Filtros encadeados**: Múltiplas condições
- **Lógica de negócio**: Regras específicas do domínio
- **Imutabilidade**: Retorna novas coleções

### 6. Camada de Recurso (Controllers)

#### UserResource.java
```java
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {
    
    @Inject
    private UserService userService;
    
    @GET
    public Response getUsers(@QueryParam("role") String role) {
        // Implementação
    }
}
```

**Explicação:**
- **@Path**: Define rota base
- **@Produces/@Consumes**: Especifica formato JSON
- **@Inject**: Injeção de dependência CDI
- **@QueryParam**: Parâmetros de consulta
- **Response**: Wrapper para códigos HTTP e dados

**Padrões utilizados:**
- **RESTful**: Verbos HTTP semânticos
- **Status Codes**: 200, 201, 404, 500 apropriados
- **Validação**: Verificações de entrada
- **Error Handling**: Tratamento de exceções

---

## ⚛️ Frontend - React + TypeScript

### 1. Estrutura de Diretórios

```
src/
├── components/
│   ├── layout/      # Layout da aplicação
│   ├── pages/       # Páginas principais
│   └── ui/          # Componentes reutilizáveis
├── hooks/           # Hooks customizados
├── services/        # Comunicação com API
├── types/           # Definições TypeScript
└── test/            # Configuração de testes
```

### 2. Tipos TypeScript (`types/index.ts`)

```typescript
export interface User {
  id: number;
  name: string;
  email: string;
  role: UserRole;
  active: boolean;
  createdAt: string;
}

export enum UserRole {
  CANDIDATE = 'CANDIDATE',
  INTERVIEWER = 'INTERVIEWER',
  ADMIN = 'ADMIN'
}
```

**Explicação:**
- **Interfaces**: Contratos de dados
- **Enums**: Valores constantes tipados
- **Consistência**: Mesma estrutura do backend
- **Type Safety**: Prevenção de erros em tempo de compilação

### 3. Serviço de API (`services/api.ts`)

```typescript
class ApiService {
  private baseUrl = 'http://localhost:8080/interview-backend/api';

  async getUsers(): Promise<User[]> {
    const response = await fetch(`${this.baseUrl}/users`);
    if (!response.ok) {
      throw new Error('Failed to fetch users');
    }
    return response.json();
  }
}
```

**Explicação:**
- **Classe singleton**: Instância única
- **Async/Await**: Programação assíncrona moderna
- **Error Handling**: Tratamento de erros HTTP
- **Type Safety**: Retornos tipados
- **Fetch API**: Nativo do browser

### 4. Hook Customizado (`hooks/useApi.ts`)

```typescript
export function useApi<T>(apiCall: () => Promise<T>) {
  const [data, setData] = useState<T | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    apiCall()
      .then(setData)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  return { data, loading, error, refetch };
}
```

**Explicação:**
- **Generic**: Reutilizável para qualquer tipo
- **Estado local**: useState para dados, loading, erro
- **Side Effects**: useEffect para chamadas API
- **Refetch**: Função para recarregar dados
- **Error Handling**: Captura e exposição de erros

### 5. Componente de Layout (`components/layout/Layout.tsx`)

```typescript
interface LayoutProps {
  children: React.ReactNode;
  currentPage: string;
  onNavigate: (page: string) => void;
}

const Layout: React.FC<LayoutProps> = ({ children, currentPage, onNavigate }) => {
  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow-sm border-b">
        {/* Navegação */}
      </header>
      
      {/* Main Content */}
      <main className="max-w-7xl mx-auto py-6 px-4">
        {children}
      </main>
    </div>
  );
};
```

**Explicação:**
- **Props Interface**: Tipagem das propriedades
- **React.FC**: Tipo funcional component
- **Children**: Composição de componentes
- **Tailwind CSS**: Classes utilitárias
- **Responsivo**: Design adaptável

### 6. Páginas Principais

#### Dashboard.tsx
```typescript
const Dashboard: React.FC = () => {
  const { data: users, loading: usersLoading } = useApi(() => apiService.getUsers());
  const { data: interviews, loading: interviewsLoading } = useApi(() => apiService.getInterviews());

  if (usersLoading || interviewsLoading) {
    return <div>Carregando...</div>;
  }

  return (
    <div className="space-y-6">
      {/* KPI Cards */}
      {/* Recent Activity */}
      {/* Quick Actions */}
    </div>
  );
};
```

**Explicação:**
- **Hooks customizados**: Reutilização de lógica
- **Loading states**: UX durante carregamento
- **Composição**: Divisão em seções lógicas
- **Grid system**: Layout responsivo

#### Users.tsx
```typescript
const Users: React.FC = () => {
  const { data: users, loading, refetch } = useApi(() => apiService.getUsers());
  const [selectedRole, setSelectedRole] = useState<'ALL' | UserRole>('ALL');

  const filteredUsers = users?.filter(user => 
    selectedRole === 'ALL' || user.role === selectedRole
  ) || [];

  return (
    <div className="space-y-6">
      {/* Filters */}
      {/* Users Table */}
    </div>
  );
};
```

**Explicação:**
- **Estado local**: Filtros da interface
- **Computed values**: Dados derivados
- **Conditional rendering**: Renderização condicional
- **Event handlers**: Manipulação de eventos

### 7. Componentes UI (Shadcn/UI)

```typescript
// Exemplo: Button component
interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'default' | 'outline' | 'ghost';
  size?: 'sm' | 'md' | 'lg';
}

const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
  ({ className, variant = 'default', size = 'md', ...props }, ref) => {
    return (
      <button
        className={cn(buttonVariants({ variant, size, className }))}
        ref={ref}
        {...props}
      />
    );
  }
);
```

**Explicação:**
- **Extends**: Herança de props HTML
- **Variants**: Diferentes estilos
- **forwardRef**: Referência para elemento DOM
- **Class Variance Authority**: Gerenciamento de classes CSS
- **Composição**: Reutilização e flexibilidade

---

## 🧪 Testes

### 1. Testes Backend (JUnit 5)

```java
@Test
void testSaveUser() {
    // Arrange
    User user = new User("João Silva", "joao@email.com", UserRole.CANDIDATE);
    
    // Act
    User savedUser = userService.save(user);
    
    // Assert
    assertNotNull(savedUser);
    assertNotNull(savedUser.getId());
    assertEquals("João Silva", savedUser.getName());
    assertTrue(savedUser.isActive());
}
```

**Explicação:**
- **AAA Pattern**: Arrange, Act, Assert
- **JUnit 5**: Framework moderno de testes
- **Assertions**: Verificações específicas
- **Test isolation**: Cada teste independente

### 2. Testes Frontend (Vitest + RTL)

```typescript
describe('Layout Component', () => {
  it('renders the layout with header and navigation', () => {
    render(
      <Layout currentPage="dashboard" onNavigate={mockOnNavigate}>
        <div>Test Content</div>
      </Layout>
    );

    expect(screen.getByText('🎯 Sistema de Entrevistas')).toBeInTheDocument();
    expect(screen.getByText('Dashboard')).toBeInTheDocument();
  });
});
```

**Explicação:**
- **Vitest**: Framework de testes rápido
- **React Testing Library**: Testes focados no usuário
- **Mock functions**: Simulação de dependências
- **DOM queries**: Busca por elementos renderizados

---

## 🔄 CI/CD Pipeline

### 1. GitHub Actions Workflow

```yaml
name: CI/CD Pipeline

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

jobs:
  backend-tests:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v4
    - uses: actions/setup-java@v4
    - run: mvn clean test
```

**Explicação:**
- **Triggers**: Push e PR em branches específicas
- **Jobs paralelos**: Backend e frontend independentes
- **Caching**: Otimização de dependências
- **Artifacts**: Preservação de builds
- **Multi-stage**: Deploy condicional por branch

### 2. Dependabot Configuration

```yaml
version: 2
updates:
  - package-ecosystem: "maven"
    directory: "/backend/interview-backend"
    schedule:
      interval: "weekly"
```

**Explicação:**
- **Automated updates**: Dependências sempre atualizadas
- **Security**: Patches de segurança automáticos
- **Multiple ecosystems**: Maven e npm
- **Controlled updates**: Limites e reviewers

---

## 🎯 Padrões e Boas Práticas

### 1. Backend
- **Separation of Concerns**: Camadas bem definidas
- **Dependency Injection**: CDI para baixo acoplamento
- **RESTful API**: Padrões REST consistentes
- **Error Handling**: Tratamento robusto de erros
- **Thread Safety**: Estruturas concorrentes

### 2. Frontend
- **Component Composition**: Reutilização e flexibilidade
- **Type Safety**: TypeScript em todo código
- **Custom Hooks**: Abstração de lógica
- **Responsive Design**: Mobile-first approach
- **Performance**: Lazy loading e otimizações

### 3. Testes
- **Unit Tests**: Cobertura de lógica de negócio
- **Integration Tests**: Fluxos completos
- **Component Tests**: Comportamento de UI
- **Mocking**: Isolamento de dependências

### 4. DevOps
- **Automated Testing**: Testes em cada commit
- **Continuous Integration**: Build automático
- **Security Scanning**: Análise de vulnerabilidades
- **Dependency Management**: Atualizações automáticas

---

## 📈 Decisões Arquiteturais

### 1. Por que Java EE?
- **Enterprise Ready**: Padrões consolidados
- **Dependency Injection**: CDI nativo
- **JAX-RS**: API REST padronizada
- **Portabilidade**: Múltiplos servidores de aplicação

### 2. Por que React + TypeScript?
- **Type Safety**: Redução de bugs
- **Component Model**: Reutilização e manutenibilidade
- **Ecosystem**: Vasta biblioteca de componentes
- **Performance**: Virtual DOM e otimizações

### 3. Por que In-Memory Storage?
- **Simplicidade**: Foco na arquitetura
- **Demonstração**: Facilita execução
- **Prototipagem**: Desenvolvimento rápido
- **Extensibilidade**: Fácil migração para BD

### 4. Por que GitHub Actions?
- **Integração**: Nativo do GitHub
- **Flexibilidade**: Workflows customizáveis
- **Gratuito**: Para repositórios públicos
- **Ecosystem**: Marketplace de actions

---

**Este documento serve como guia técnico completo do sistema, demonstrando conhecimento em arquitetura, padrões de desenvolvimento e boas práticas de engenharia de software.**

