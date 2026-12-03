package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.web.dto.ClientDTO;

import java.util.List;

public interface IClientService {
    ClientDTO creer(ClientDTO dto);
    default ClientDTO create(ClientDTO dto) {
        return creer(dto);
    }

    ClientDTO obtenirParId(Long id);
    default ClientDTO findById(Long id) {
        return obtenirParId(id);
    }

    List<ClientDTO> listerToutes();
    default List<ClientDTO> findAll() {
        return listerToutes();
    }

    ClientDTO update(Long id, ClientDTO dto);
    void deleteById(Long id);
    long count();
    boolean existsById(Long id);

    ClientDTO findByEmail(String email);
    List<ClientDTO> rechercherClients(String keyword);

    ClientDTO findByNumPermis(String numPermis);
    List<ClientDTO> findByNomContaining(String nom);
    boolean existsByEmail(String email);
}
