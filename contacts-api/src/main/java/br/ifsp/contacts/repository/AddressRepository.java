package br.ifsp.contacts.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.ifsp.contacts.model.Address;
import java.util.List;

/**
 * Repositório para gerenciar operações CRUD da entidade Address
 */
public interface AddressRepository extends JpaRepository<Address, Long> {
    
    /**
     * Busca todos os endereços de um contato específico
     * @param contactId ID do contato
     * @return Lista de endereços do contato
     */
    List<Address> findByContactId(Long contactId);
}
