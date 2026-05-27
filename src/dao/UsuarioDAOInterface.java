package dao;

import model.Usuario;

public interface UsuarioDAOInterface {
    Usuario login(String username, String password);
}
