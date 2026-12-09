const params = new URLSearchParams(location.search);
if (params.has('erro')) {
  mostrarMensagem('Login ou senha inválidos.');
} else if (params.has('logout')) {
  mostrarMensagem('Você saiu do sistema.', 'sucesso');
}