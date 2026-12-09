const PAGINAS = [
  ['index.html', 'Início'],
  ['produtos.html', 'Produtos'],
  ['categorias.html', 'Categorias'],
  ['movimentacoes.html', 'Movimentações'],
  ['historico.html', 'Histórico'],
];

function mostrarMensagem(texto, tipo = 'erro') {
  const el = document.getElementById('mensagem');
  el.textContent = texto;
  el.className = 'alerta ' + (tipo === 'sucesso' ? 'alerta-sucesso' : 'alerta-erro');
}

function limparMensagem() {
  const el = document.getElementById('mensagem');
  el.textContent = '';
  el.className = '';
}

function textoDoErro(status, corpo) {
  if (typeof corpo === 'string' && corpo) return corpo;
  if (status === 400) return 'Dados inválidos. Verifique os campos e tente novamente.';
  if (status === 403) return 'Acesso negado.';
  if (status === 404) return 'Registro não encontrado.';
  return 'Erro inesperado no servidor (' + status + ').';
}

async function api(url, metodo = 'GET', corpo) {
  let resp;
  try {
    resp = await fetch(url, {
      method: metodo,
      headers: { 'Content-Type': 'application/json' },
      body: corpo === undefined ? undefined : JSON.stringify(corpo),
    });
  } catch {
    throw new Error('Não foi possível conectar ao servidor.');
  }

  if (resp.status === 401 || (resp.redirected && resp.url.includes('/login'))) {
    location.href = 'login.html';
    throw new Error('Sessão expirada. Faça login novamente.');
  }

  const texto = await resp.text();
  let dados = texto;
  try { dados = texto ? JSON.parse(texto) : null; } catch { /* texto puro */ }

  if (!resp.ok) throw new Error(textoDoErro(resp.status, dados));
  return dados;
}

function formatarMoeda(valor) {
  return Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

function formatarData(valor) {
  const d = Array.isArray(valor)
    ? new Date(valor[0], valor[1] - 1, valor[2], valor[3] || 0, valor[4] || 0, valor[5] || 0)
    : new Date(valor);
  return isNaN(d) ? '' : d.toLocaleString('pt-BR');
}


function criarLinha(valores, acoes = []) {
  const tr = document.createElement('tr');
  valores.forEach(v => {
    const td = document.createElement('td');
    td.textContent = v ?? '';
    tr.appendChild(td);
  });
  if (acoes.length) {
    const td = document.createElement('td');
    td.className = 'acoes';
    acoes.forEach(([rotulo, funcao, classe = 'botao-sec']) => {
      const b = document.createElement('button');
      b.type = 'button';
      b.className = 'botao ' + classe;
      b.textContent = rotulo;
      b.addEventListener('click', funcao);
      td.appendChild(b);
    });
    tr.appendChild(td);
  }
  return tr;
}

function preencherTabela(tbody, itens, montarLinha, colunas, textoVazio) {
  tbody.replaceChildren();
  if (!itens.length) {
    const tr = document.createElement('tr');
    const td = document.createElement('td');
    td.colSpan = colunas;
    td.className = 'vazio';
    td.textContent = textoVazio;
    tr.appendChild(td);
    tbody.appendChild(tr);
    return;
  }
  itens.forEach(item => tbody.appendChild(montarLinha(item)));
}

async function montarMenu() {
  const nav = document.getElementById('menu');
  if (!nav) return;

  const atual = location.pathname.split('/').pop() || 'index.html';
  PAGINAS.forEach(([href, nome]) => {
    const a = document.createElement('a');
    a.href = href;
    a.textContent = nome;
    if (href === atual) a.className = 'ativo';
    nav.appendChild(a);
  });

  const lado = document.createElement('span');
  lado.className = 'menu-usuario';
  const quem = document.createElement('span');
  const sair = document.createElement('button');
  sair.type = 'button';
  sair.className = 'botao botao-sec';
  sair.textContent = 'Sair';
  sair.addEventListener('click', async () => {
    try { await fetch('/logout', { method: 'POST' }); } finally { location.href = 'login.html?logout=true'; }
  });
  lado.append(quem, sair);
  nav.appendChild(lado);

  try { quem.textContent = 'Olá, ' + await api('/api/usuarios/logado'); } catch { /* sem sessão: api() já redireciona */ }
}

document.addEventListener('DOMContentLoaded', montarMenu);