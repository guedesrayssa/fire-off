"""
Simulação da Modelagem Matemática - Alocação de Recursos para Combate a Incêndios
==================================================================================

Este script implementa:
- Grafo bipartido G = (I ∪ J, E) onde I = recursos e J = ocorrências
- Cálculo de T_ij (tempo de resposta) e C_ij (custo de alocação)
- Visualização do grafo com pesos nas arestas
- Solução ótima de alocação via programação linear inteira

Fórmulas utilizadas:
    T_ij = t_i + dist_ij / v_i + Δh_ij * w_h
    C_ij = alpha * T_ij + beta / R_j
    
Função objetivo:
    min Z = Σ_i Σ_j C_ij * x_ij
"""

import numpy as np
import matplotlib.pyplot as plt
import networkx as nx
from scipy.optimize import milp, LinearConstraint, Bounds
from dataclasses import dataclass
from typing import List, Tuple
import warnings
warnings.filterwarnings('ignore')


# =============================================================================
# Estruturas de Dados
# =============================================================================

@dataclass
class Recurso:
    """Representa um recurso disponível (brigada, caminhão, aeronave, etc.)"""
    id: int
    nome: str
    tipo: str  # 'brigada', 'caminhao', 'aeronave'
    lat: float  # latitude
    lon: float  # longitude
    altitude: float  # altitude em metros
    tempo_saida: float  # t_i - tempo de mobilização (minutos)
    velocidade: float  # v_i - velocidade média (km/h)
    disponivel: bool  # a_i


@dataclass
class Ocorrencia:
    """Representa uma ocorrência de incêndio"""
    id: int
    nome: str
    lat: float
    lon: float
    altitude: float
    num_focos: int  # d_j - número de focos ativos
    risco: int  # r_j - fator de risco (0 a 5)


# =============================================================================
# Parâmetros do Modelo
# =============================================================================

W_H = 0.5  # Peso do diferencial de altitude (minutos por metro)


# =============================================================================
# Funções de Cálculo
# =============================================================================

def calcular_distancia(lat1: float, lon1: float, lat2: float, lon2: float) -> float:
    """
    Calcula distância aproximada em km usando fórmula de Haversine simplificada.
    """
    R = 6371  # Raio da Terra em km
    dlat = np.radians(lat2 - lat1)
    dlon = np.radians(lon2 - lon1)
    a = np.sin(dlat/2)**2 + np.cos(np.radians(lat1)) * np.cos(np.radians(lat2)) * np.sin(dlon/2)**2
    c = 2 * np.arctan2(np.sqrt(a), np.sqrt(1-a))
    return R * c


def calcular_T_ij(recurso: Recurso, ocorrencia: Ocorrencia, w_h: float = W_H) -> float:
    """
    Calcula o tempo de resposta T_ij do recurso i à ocorrência j.
    
    T_ij = t_i + dist_ij / v_i + Δh_ij * w_h
    
    Args:
        recurso: Recurso i
        ocorrencia: Ocorrência j
        w_h: Peso do diferencial de altitude
        
    Returns:
        Tempo de resposta em minutos
    """
    # Distância direta (sem rastreadores)
    dist_ij = calcular_distancia(recurso.lat, recurso.lon, ocorrencia.lat, ocorrencia.lon)
    
    # Diferencial de altitude (valor absoluto)
    delta_h_ij = abs(ocorrencia.altitude - recurso.altitude) / 100  # Normalizado por 100m
    
    # Tempo de deslocamento (convertendo km/h para km/min)
    tempo_deslocamento = dist_ij / (recurso.velocidade / 60)
    
    # T_ij = tempo de saída + tempo de deslocamento + penalidade de altitude
    T_ij = recurso.tempo_saida + tempo_deslocamento + delta_h_ij * w_h
    
    return T_ij


def calcular_C_ij(T_ij: float, r_j: float, alpha, beta) -> float:
    """
    Calcula o custo de alocação C_ij.
    
    C_ij = alpha * T_ij + beta/r_j
    
    Combina linearmente o tempo de deslocamento e o risco da ocorrencia com os parametros alpha e beta para ajustar o impacto do tempo e do risco no calculo do custo
    
    Args:
        T_ij: Tempo de resposta (minutos)
        r_j: Fator de risco da ocorrência j (0 a 1)
        
    Returns:
        Custo de alocação
    """
    return alpha * T_ij + beta/r_j


# =============================================================================
# Construção do Grafo
# =============================================================================

def construir_grafo(recursos: List[Recurso], ocorrencias: List[Ocorrencia]) -> Tuple[nx.Graph, np.ndarray, np.ndarray]:
    """
    Constrói o grafo bipartido G = (I ∪ J, E) com pesos C_ij.
    
    Returns:
        G: Grafo NetworkX
        T_matrix: Matriz de tempos T_ij
        C_matrix: Matriz de custos C_ij
    """
    G = nx.Graph()
    
    n_recursos = len(recursos)
    n_ocorrencias = len(ocorrencias)
    
    T_matrix = np.zeros((n_recursos, n_ocorrencias))
    C_matrix = np.zeros((n_recursos, n_ocorrencias))
    
    # Adicionar nós de recursos (conjunto I)
    for r in recursos:
        G.add_node(f"R{r.id}", 
                   bipartite=0, 
                   tipo='recurso',
                   nome=r.nome,
                   subtipo=r.tipo,
                   disponivel=r.disponivel)
    
    # Adicionar nós de ocorrências (conjunto J)
    for o in ocorrencias:
        G.add_node(f"O{o.id}", 
                   bipartite=1, 
                   tipo='ocorrencia',
                   nome=o.nome,
                   focos=o.num_focos,
                   risco=o.risco)
    
    # Adicionar arestas com pesos C_ij
    for i, r in enumerate(recursos):
        if not r.disponivel:
            continue
        for j, o in enumerate(ocorrencias):
            T_ij = calcular_T_ij(r, o)
            C_ij = calcular_C_ij(T_ij, o.risco, 2, 1)
            
            T_matrix[i, j] = T_ij
            C_matrix[i, j] = C_ij
            
            G.add_edge(f"R{r.id}", f"O{o.id}", 
                      T_ij=round(T_ij, 2),
                      C_ij=round(C_ij, 2),
                      weight=C_ij)
    
    return G, T_matrix, C_matrix


# =============================================================================
# Otimização - Encontrar Solução Ótima
# =============================================================================

def resolver_alocacao(recursos: List[Recurso], ocorrencias: List[Ocorrencia], 
                      C_matrix: np.ndarray) -> np.ndarray:
    """
    Resolve o problema de alocação ótima via Programação Linear Inteira.
    
    min Z = Σ_i Σ_j C_ij * x_ij
    
    Sujeito a:
        - Cada recurso disponível pode atender no máximo 1 ocorrência
        - Cada ocorrência deve receber pelo menos 1 recurso
        
    Returns:
        x_matrix: Matriz binária de alocação x_ij
    """
    n_recursos = len(recursos)
    n_ocorrencias = len(ocorrencias)
    n_vars = n_recursos * n_ocorrencias
    
    # Vetor de custos (função objetivo)
    c = C_matrix.flatten()
    
    # Substituir infinitos por valor muito alto
    c = np.where(np.isinf(c), 1e6, c)
    
    # Restrição 1: Cada recurso disponível atende no máximo 1 ocorrência
    # Σ_j x_ij <= a_i para todo i
    A_recursos = []
    b_recursos_upper = []
    for i, r in enumerate(recursos):
        row = np.zeros(n_vars)
        for j in range(n_ocorrencias):
            row[i * n_ocorrencias + j] = 1
        A_recursos.append(row)
        b_recursos_upper.append(1 if r.disponivel else 0)
    
    A_recursos = np.array(A_recursos)
    b_recursos_upper = np.array(b_recursos_upper)
    
    # Restrição 2: Cada ocorrência recebe pelo menos 1 recurso
    # Σ_i x_ij >= 1 para todo j
    A_ocorrencias = []
    b_ocorrencias_lower = []
    for j in range(n_ocorrencias):
        row = np.zeros(n_vars)
        for i in range(n_recursos):
            row[i * n_ocorrencias + j] = 1
        A_ocorrencias.append(row)
        b_ocorrencias_lower.append(1)
    
    A_ocorrencias = np.array(A_ocorrencias)
    b_ocorrencias_lower = np.array(b_ocorrencias_lower)
    
    # Montar constraints
    constraints = [
        LinearConstraint(A_recursos, -np.inf, b_recursos_upper),
        LinearConstraint(A_ocorrencias, b_ocorrencias_lower, np.inf)
    ]
    
    # Bounds: x_ij ∈ {0, 1} 
    bounds = Bounds(0, 1)
    
    # Indicar que são variáveis inteiras
    integrality = np.ones(n_vars)
    
    # Resolver
    result = milp(c, constraints=constraints, bounds=bounds, integrality=integrality)
    
    if result.success:
        x_flat = np.round(result.x).astype(int)
        x_matrix = x_flat.reshape((n_recursos, n_ocorrencias))
        return x_matrix
    else:
        print("Aviso: Não foi possível encontrar solução ótima. Usando heurística gulosa.")
        return resolver_heuristica_gulosa(recursos, ocorrencias, C_matrix)


def resolver_heuristica_gulosa(recursos: List[Recurso], ocorrencias: List[Ocorrencia],
                                C_matrix: np.ndarray) -> np.ndarray:
    """
    Heurística gulosa: aloca recursos às ocorrências em ordem crescente de C_ij.
    """
    n_recursos = len(recursos)
    n_ocorrencias = len(ocorrencias)
    
    x_matrix = np.zeros((n_recursos, n_ocorrencias), dtype=int)
    recurso_usado = [False] * n_recursos
    ocorrencia_atendida = [False] * n_ocorrencias
    
    # Lista de todas as alocações possíveis ordenadas por custo
    alocacoes = []
    for i in range(n_recursos):
        if recursos[i].disponivel:
            for j in range(n_ocorrencias):
                if not np.isinf(C_matrix[i, j]):
                    alocacoes.append((C_matrix[i, j], i, j))
    
    alocacoes.sort(key=lambda x: x[0])
    
    # Alocar gulosamatente
    for _, i, j in alocacoes:
        if not recurso_usado[i] and not ocorrencia_atendida[j]:
            x_matrix[i, j] = 1
            recurso_usado[i] = True
            ocorrencia_atendida[j] = True
    
    return x_matrix


# =============================================================================
# Visualização
# =============================================================================


def visualizar_grafo(G: nx.Graph, x_matrix: np.ndarray, recursos: List['Recurso'], 
                     ocorrencias: List['Ocorrencia'], save_path: str = None):
    
    fig, axes = plt.subplots(1, 2, figsize=(20, 9))
    
    pos = {}
    recursos_nodes = [f"R{r.id}" for r in recursos]
    ocorrencias_nodes = [f"O{o.id}" for o in ocorrencias]
    
    for i, node in enumerate(recursos_nodes):
        pos[node] = (0, len(recursos_nodes) - i - 1)
    for i, node in enumerate(ocorrencias_nodes):
        pos[node] = (2, len(ocorrencias_nodes) - i - 1)

    # Offset dos labels dos nós
    pos_labels = {}
    for node, coords in pos.items():
        x, y = coords
        if node.startswith('R'):
            pos_labels[node] = (x - 0.15, y)
        else:
            pos_labels[node] = (x + 0.15, y)

    bbox_style_nodes = dict(boxstyle='round,pad=0.3', facecolor='white', alpha=0.8, edgecolor='gray')

    ax1 = axes[0]
    
    edges = G.edges(data=True)
    edge_colors = []
    edge_widths = []
    for u, v, data in edges:
        C_ij = data.get('C_ij', 0)
        normalized = min(C_ij / 100, 1.0)
        edge_colors.append(plt.cm.RdYlGn_r(normalized))
        edge_widths.append(1.5)
    
    nx.draw_networkx_edges(G, pos, ax=ax1, edge_color=edge_colors, width=edge_widths, alpha=0.5)
    
    recursos_disp = [f"R{r.id}" for r in recursos if r.disponivel]
    recursos_indisp = [f"R{r.id}" for r in recursos if not r.disponivel]
    
    nx.draw_networkx_nodes(G, pos, nodelist=recursos_disp, ax=ax1,
                          node_color='#3498db', node_size=900, node_shape='o', edgecolors='black')
    nx.draw_networkx_nodes(G, pos, nodelist=recursos_indisp, ax=ax1,
                          node_color='#95a5a6', node_size=900, node_shape='o', edgecolors='black')
    
    for o in ocorrencias:
        node = f"O{o.id}"
        size = 700 + o.risco * 600
        color = plt.cm.Reds(0.3 + o.risco * 0.7)
        nx.draw_networkx_nodes(G, pos, nodelist=[node], ax=ax1,
                              node_color=[color], node_size=size, node_shape='o', edgecolors='black')
    
    labels = {f"R{r.id}": f"{r.nome}\n({r.tipo})" for r in recursos}
    labels.update({f"O{o.id}": f"{o.nome}\nFocos:{o.num_focos}\nRisco:{o.risco:.1f}" for o in ocorrencias})
    
    # Labels dos nós com bbox para leitura
    nx.draw_networkx_labels(G, pos_labels, {n: l for n, l in labels.items() if n.startswith('R')}, 
                            ax=ax1, font_size=8, horizontalalignment='right', verticalalignment='center', bbox=bbox_style_nodes)
    nx.draw_networkx_labels(G, pos_labels, {n: l for n, l in labels.items() if n.startswith('O')}, 
                            ax=ax1, font_size=8, horizontalalignment='left', verticalalignment='center', bbox=bbox_style_nodes)
    
    # Labels das arestas do Gráfico 1
    edge_labels = {(u, v): f"{d['C_ij']:.0f}" for u, v, d in edges}
    nx.draw_networkx_edge_labels(G, pos, edge_labels, ax=ax1, font_size=7, alpha=1.0, 
                                 bbox=dict(boxstyle='round', facecolor='white', alpha=0.7, edgecolor='none'),
                                 rotate=False)
    
    ax1.set_title('Visão Geral dos Custos (C_ij)', fontsize=12, fontweight='bold')
    ax1.set_xlim(-1.2, 3.2)
    ax1.axis('off')

    # ================================================================
    # Gráfico 2: Solução ótima 
    # ================================================================
    ax2 = axes[1]
    
    arestas_solucao = []
    custo_total = 0
    for i, r in enumerate(recursos):
        for j, o in enumerate(ocorrencias):
            if x_matrix[i, j] == 1:
                u, v = f"R{r.id}", f"O{o.id}"
                arestas_solucao.append((u, v))
                edge_data = G.get_edge_data(u, v)
                if edge_data: custo_total += edge_data['C_ij']
    
    all_edges = list(G.edges())
    non_selected = [e for e in all_edges if e not in arestas_solucao and (e[1], e[0]) not in arestas_solucao]
    nx.draw_networkx_edges(G, pos, edgelist=non_selected, ax=ax2, 
                          edge_color='#ecf0f1', width=1, alpha=0.3)
    
    nx.draw_networkx_edges(G, pos, edgelist=arestas_solucao, ax=ax2,
                          edge_color='#27ae60', width=3, alpha=1.0)
    
    # Desenhar nós e labels dos nós
    nx.draw_networkx_nodes(G, pos, nodelist=recursos_disp, ax=ax2,
                          node_color='#3498db', node_size=900, node_shape='o', edgecolors='black')
    nx.draw_networkx_nodes(G, pos, nodelist=recursos_indisp, ax=ax2,
                          node_color='#95a5a6', node_size=900, node_shape='o', edgecolors='black')
    for o in ocorrencias:
        node = f"O{o.id}"
        size = 700 + o.risco * 600
        color = plt.cm.Reds(0.3 + o.risco * 0.7)
        nx.draw_networkx_nodes(G, pos, nodelist=[node], ax=ax2,
                              node_color=[color], node_size=size, node_shape='o', edgecolors='black')
    
    nx.draw_networkx_labels(G, pos_labels, {n: l for n, l in labels.items() if n.startswith('R')}, 
                            ax=ax2, font_size=8, horizontalalignment='right', bbox=bbox_style_nodes)
    nx.draw_networkx_labels(G, pos_labels, {n: l for n, l in labels.items() if n.startswith('O')}, 
                            ax=ax2, font_size=8, horizontalalignment='left', bbox=bbox_style_nodes)
    
    bbox_style_sol = dict(boxstyle='round', facecolor='white', alpha=0.95, edgecolor='#27ae60')
    
    # Iteramos sobre as arestas da solução com um índice 'i'
    for i, (u, v) in enumerate(arestas_solucao):
        data = G.get_edge_data(u, v)
        if data:
            label_text = f"T={data['T_ij']:.0f}\nC={data['C_ij']:.0f}"
            
            position = 0.3 if i % 2 == 0 else 0.7
            
            nx.draw_networkx_edge_labels(G, pos, edge_labels={(u, v): label_text}, ax=ax2,
                                         font_size=8, font_color='#006400',
                                         label_pos=position,
                                         bbox=bbox_style_sol, rotate=False)
    
    ax2.set_title(f'Alocação Otimizada (Custo Total: {custo_total:.2f})', 
                  fontsize=12, fontweight='bold')
    ax2.set_xlim(-1.2, 3.2)
    ax2.axis('off')
    
    plt.tight_layout()
    
    if save_path:
        plt.savefig(save_path, dpi=150, bbox_inches='tight')
        print(f"✓ Grafo salvo em: {save_path}")
    
    plt.show()


def imprimir_solucao(x_matrix: np.ndarray, T_matrix: np.ndarray, C_matrix: np.ndarray,
                     recursos: List[Recurso], ocorrencias: List[Ocorrencia]):
    """Imprime detalhes da solução encontrada."""
    
    print("\n" + "="*70)
    print("SOLUÇÃO ÓTIMA DE ALOCAÇÃO")
    print("="*70)
    
    custo_total = 0
    tempo_total = 0
    
    for i, r in enumerate(recursos):
        for j, o in enumerate(ocorrencias):
            if x_matrix[i, j] == 1:
                print(f"\n✓ {r.nome} ({r.tipo}) → {o.nome}")
                print(f"  • Tempo de resposta T_ij: {T_matrix[i,j]:.1f} minutos")
                print(f"  • Custo de alocação C_ij: {C_matrix[i,j]:.2f}")
                print(f"  • Ocorrência: {o.num_focos} focos, risco {o.risco:.1f}")
                custo_total += C_matrix[i, j]
                tempo_total += T_matrix[i, j]
    
    print("\n" + "-"*70)
    print(f"CUSTO TOTAL (Z): {custo_total:.2f}")
    print(f"TEMPO TOTAL DE RESPOSTA: {tempo_total:.1f} minutos")
    print("="*70)


# =============================================================================
# Dados de Exemplo - Simulação
# =============================================================================

def criar_dados_simulados():
    """Cria dados simulados para demonstração."""
    
    # Recursos disponíveis (I)
    recursos = [
        Recurso(1, "Brigada Alpha", "brigada", -23.55, -46.63, 760, 
                tempo_saida=5, velocidade=40, disponivel=True),
        Recurso(2, "Brigada Beta", "brigada", -23.48, -46.58, 720,
                tempo_saida=8, velocidade=35, disponivel=True),
        Recurso(3, "Caminhão 01", "caminhao", -23.60, -46.70, 800,
                tempo_saida=10, velocidade=50, disponivel=True),
        Recurso(4, "Caminhão 02", "caminhao", -23.52, -46.55, 750,
                tempo_saida=12, velocidade=45, disponivel=False),  # Indisponível
        Recurso(5, "Aeronave H1", "aeronave", -23.45, -46.48, 700,
                tempo_saida=15, velocidade=200, disponivel=True),
    ]
    
    # Ocorrências ativas (J)
    ocorrencias = [
        Ocorrencia(1, "Foco Serra", -23.70, -46.80, 950, num_focos=3, risco=4),
        Ocorrencia(2, "Foco Vale", -23.40, -46.50, 680, num_focos=1, risco=2),
        Ocorrencia(3, "Foco Industrial", -23.58, -46.65, 780, num_focos=5, risco=5),
    ]
    
    return recursos, ocorrencias


# =============================================================================
# Main
# =============================================================================

def main():
    print("="*70)
    print("SIMULAÇÃO DA MODELAGEM MATEMÁTICA")
    print("Alocação de Recursos para Combate a Incêndios")
    print("="*70)
    
    # Criar dados simulados
    recursos, ocorrencias = criar_dados_simulados()
    
    print(f"\n📍 Recursos disponíveis (I): {len(recursos)}")
    for r in recursos:
        status = "✓ Disponível" if r.disponivel else "✗ Indisponível"
        print(f"   R{r.id}: {r.nome} ({r.tipo}) - {status}")
    
    print(f"\n🔥 Ocorrências ativas (J): {len(ocorrencias)}")
    for o in ocorrencias:
        print(f"   O{o.id}: {o.nome} - {o.num_focos} focos, risco={o.risco:.2f}")
    
    # Construir grafo
    print("\n🔗 Construindo grafo bipartido G = (I ∪ J, E)...")
    G, T_matrix, C_matrix = construir_grafo(recursos, ocorrencias)
    print(f"   Nós: {G.number_of_nodes()}")
    print(f"   Arestas: {G.number_of_edges()}")
    
    # Mostrar matriz de custos
    print("\n📊 Matriz de Custos C_ij:")
    print("   (linhas = recursos, colunas = ocorrências)")
    header = "        " + "  ".join([f"O{o.id:^6}" for o in ocorrencias])
    print(header)
    for i, r in enumerate(recursos):
        row = f"   R{r.id}  "
        for j in range(len(ocorrencias)):
            if r.disponivel and not np.isinf(C_matrix[i, j]):
                row += f"{C_matrix[i, j]:^8.2f}"
            else:
                row += f"{'--':^8}"
        print(row)
    
    # Resolver alocação ótima
    print("\n⚙️  Resolvendo problema de otimização...")
    print("   min Z = Σ_i Σ_j C_ij · x_ij")
    x_matrix = resolver_alocacao(recursos, ocorrencias, C_matrix)
    
    # Imprimir solução
    imprimir_solucao(x_matrix, T_matrix, C_matrix, recursos, ocorrencias)
    
    # Visualizar grafo
    print("\n📈 Gerando visualização do grafo...")
    visualizar_grafo(G, x_matrix, recursos, ocorrencias, 
                     save_path="artefatos/grafo_alocacao.png")
    
    return G, x_matrix, recursos, ocorrencias


if __name__ == "__main__":
    main()
