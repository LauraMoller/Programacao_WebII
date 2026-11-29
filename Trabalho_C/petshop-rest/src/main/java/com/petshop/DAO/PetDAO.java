package com.petshop.DAO;

import com.petshop.Model.Especie;
import com.petshop.Model.Pet;
import com.petshop.Model.Tutor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public class PetDAO extends GenericDAO<Pet> {

    public PetDAO() {
        super(Pet.class);
    }

    /** Select extra 1: pets de uma espécie. */
    public List<Pet> buscarPorEspecie(Especie especie) {
        return em.createQuery("from Pet p where p.especie = :especie", Pet.class)
                .setParameter("especie", especie)
                .getResultList();
    }

    /** Select extra 2: pets cujo nome contém o texto. */
    public List<Pet> buscarPorNome(String nome) {
        return em.createQuery("from Pet p where lower(p.nome) like lower(:nome)", Pet.class)
                .setParameter("nome", "%" + nome + "%")
                .getResultList();
    }

    /** Cria o vínculo N-N (insere uma linha em pet_tutor). */
    public void vincular(Long idPet, Long idTutor) {
        Pet pet = em.find(Pet.class, idPet);
        Tutor tutor = em.find(Tutor.class, idTutor);
        pet.getTutores().add(tutor);
    }

    /** Remove o vínculo N-N (apaga a linha de pet_tutor). */
    public void desvincular(Long idPet, Long idTutor) {
        Pet pet = em.find(Pet.class, idPet);
        pet.getTutores().removeIf(t -> t.getId().equals(idTutor));
    }
}
