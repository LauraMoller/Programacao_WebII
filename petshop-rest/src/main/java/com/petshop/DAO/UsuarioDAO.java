package com.petshop.DAO;

import com.petshop.Model.Papel;
import com.petshop.Model.Usuario;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class UsuarioDAO extends GenericDAO<Usuario> {

    public UsuarioDAO() {
        super(Usuario.class);
    }

    /** Usado no login. */
    public Optional<Usuario> buscarPorLogin(String login) {
        return em.createQuery("from Usuario u where u.login = :login", Usuario.class)
                .setParameter("login", login)
                .getResultStream()
                .findFirst();
    }

    /** Select extra 1: usuários de um papel. */
    public List<Usuario> buscarPorPapel(Papel papel) {
        return em.createQuery("from Usuario u where u.papel = :papel", Usuario.class)
                .setParameter("papel", papel)
                .getResultList();
    }

    /** Select extra 2: usuários cujo nome contém o texto. */
    public List<Usuario> buscarPorNome(String nome) {
        return em.createQuery("from Usuario u where lower(u.nome) like lower(:nome)", Usuario.class)
                .setParameter("nome", "%" + nome + "%")
                .getResultList();
    }
}
