const tbody = document.querySelector('#tabela tbody');

function montarLinha(m) {
  const tr = criarLinha([formatarData(m.dataHora), m.produto?.nome, '', m.quantidade, m.usuario?.nome]);
  const etiqueta = document.createElement('span');
  const entrada = m.tipo === 'ENTRADA';
  etiqueta.className = 'etiqueta ' + (entrada ? 'etiqueta-entrada' : 'etiqueta-saida');
  etiqueta.textContent = entrada ? 'Entrada' : 'Saída';
  tr.children[2].appendChild(etiqueta);
  return tr;
}

(async () => {
  try {
    const lista = await api('/api/movimentacoes');
    preencherTabela(tbody, lista, montarLinha, 5, 'Nenhuma movimentação registrada.');
  } catch (e) {
    mostrarMensagem(e.message);
  }
})();