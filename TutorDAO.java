package com.petshop.DAO;

import com.petshop.Model.Pet;
import com.petshop.Model.Tutor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class TutorDAO extends GenericDAO<Tutor> {

    public TutorDAO() {
        super(Tutor.class);
    }

    /** Select extra 1: tutores cujo nome contém o texto. */
    public List<Tutor> buscarPorNome(String nome) {
        return em.createQuery("from Tutor t where lower(t.nome) like lower(:nome)", Tutor.class)
                .setParameter("nome", "%" + nome + "%")
                .getResultList();
    }

    /** Select extra 2: tutor pelo telefone. */
    public Optional<Tutor> buscarPorTelefone(String telefone) {
        return em.createQuery("from Tutor t where t.telefone = :telefone", Tutor.class)
                .setParameter("telefone", telefone)
                .getResultStream()
                .findFirst();
    }

    /** Antes de apagar o tutor, desfaz os vínculos com os pets (Pet é o dono da relação). */
    @Override
    public void remover(Long id) {
        Tutor tutor = em.find(Tutor.class, id);
        for (Pet pet : tutor.getPets()) {
            pet.getTutores().remove(tutor);
        }
        em.remove(tutor);
    }
}
