# Dados Mockados - Estrutura Centralizada

Esta pasta contém todos os dados mockados utilizados pela aplicação, organizados por tipo de dado.

## 📁 Estrutura de Arquivos

### `occurrences.ts`
Contém todos os dados relacionados a ocorrências de incêndio:
- **`mockIncidents`**: Ocorrências completas no formato do backend (usado no mapa)
- **`mockKanbanOccurrences`**: Ocorrências no formato Kanban (usado na página de ocorrências)
- **`mockUnattendedOccurrences`**: Dados para tabela de ocorrências não atendidas (dashboard)
- **`mockOngoingOccurrences`**: Dados para tabela de ocorrências em andamento (dashboard)

**Usado em:**
- `/home` - Dashboard
- `/occurrences` - Página de gerenciamento de ocorrências
- `/map` - Visualização no mapa

---

### `resources.ts`
Contém todos os recursos de combate a incêndio:
- **`mockResourcesLegacy`**: Recursos no formato legado (usado na página /resources)
- **`mockResources`**: Recursos completos no formato do backend (usado no mapa)

**Usado em:**
- `/resources` - Página de gerenciamento de recursos
- `/map` - Visualização de recursos no mapa

---

### `bases.ts`
Contém as bases operacionais:
- **`mockBases`**: Lista de bases operacionais
- **`baseRegions`**: Mapeamento de regiões das bases

**Usado em:**
- `/map` - Visualização de bases no mapa

---

### `filters.ts`
Contém opções de filtros:
- **`mockAvailableLocations`**: Opções de locais/fazendas
- **`mockAvailableUnits`**: Opções de unidades operacionais

**Usado em:**
- `/occurrences` - Filtros da página de ocorrências

---

### `statistics.ts`
Contém estatísticas do dashboard:
- **`mockDashboardStatistics`**: Valores para os cards de estatísticas
- **`mockUserName`**: Nome do usuário (temporário)

**Usado em:**
- `/home` - Dashboard principal

---

### `index.ts`
Arquivo de barrel que re-exporta todos os dados mockados. Use este arquivo para importar os dados em outros componentes:

```typescript
import { 
  mockIncidents, 
  mockResourcesLegacy,
  mockDashboardStatistics 
} from '@/data';
```

## 🔄 Migração de Dados Antigos

Os dados anteriormente dispersos em vários arquivos foram consolidados aqui:

| Arquivo Antigo | Novo Local |
|----------------|------------|
| `app/(private)/occurrences/mock-kanban.ts` | `data/occurrences.ts` |
| `app/(private)/resources/mockresources.ts` | `data/resources.ts` |
| `components/ui/map/default-config.ts` (dados) | `data/occurrences.ts`, `data/resources.ts`, `data/bases.ts` |
| `components/specific/ocorrencias/ocurrencesfilterbar.tsx` (arrays) | `data/filters.ts` |

## 🎯 Próximos Passos

Quando integrar com o backend:
1. Substitua as importações de `@/data` pelas chamadas de API
2. Mantenha os tipos exportados (são úteis para TypeScript)
3. Os dados mockados podem permanecer para testes e desenvolvimento

## 💡 Exemplo de Uso

```typescript
// Antes (dados espalhados)
import { mockKanbanData } from './mock-kanban';
const unattendedOccurrences = [/* dados inline */];

// Depois (dados centralizados)
import { mockKanbanOccurrences, mockUnattendedOccurrences } from '@/data';
```
