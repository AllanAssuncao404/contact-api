package br.ifsp.contacts.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.ifsp.contacts.model.Address;
import br.ifsp.contacts.model.Contact;
import br.ifsp.contacts.repository.ContactRepository;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {
    
    @Autowired
    private ContactRepository contactRepository;

    @GetMapping    
    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    /**
     * Busca contatos pelo nome usando query parameter
     * Exemplo: GET /api/contacts/search?name=João
     * @param name Nome ou parte do nome a ser buscado
     * @return Lista de contatos que correspondem ao critério
     */
    @GetMapping("/search")
    public List<Contact> searchContactsByName(@RequestParam("name") String name) {
        return contactRepository.findByNomeContainingIgnoreCase(name);
    }

    @GetMapping("{id}")
    public Contact getContactById(@PathVariable Long id) {
        return contactRepository.findById(id).orElseThrow(() -> new RuntimeException("Contato não encontrado: " + id));
    }

    @PostMapping
    public Contact createContact(@Valid @RequestBody Contact contact) {
        return contactRepository.save(contact);
    }
    
    @PutMapping("/{id}")
    public Contact updateContact(@PathVariable Long id, @Valid @RequestBody Contact updatedContact) {
        Contact existingContact = contactRepository.findById(id).orElseThrow(
            () -> new RuntimeException("Contato não encontrado: " + id));
        
        existingContact.setNome(updatedContact.getNome());
        existingContact.setEmail(updatedContact.getEmail());
        existingContact.setTelefone(updatedContact.getTelefone());

        return contactRepository.save(existingContact);
    }

    /**
     * Atualiza parcialmente um contato existente (PATCH)
     * Apenas os campos enviados na requisição serão atualizados
     * Exemplo: PATCH /api/contacts/1 com body: {"email": "novoemail@email.com"}
     * @param id ID do contato a ser atualizado
     * @param partialContact Objeto com apenas os campos a serem atualizados
     * @return Contato atualizado ou erro 404 se não encontrado
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Contact> patchContact(@PathVariable Long id, @RequestBody Contact partialContact) {
        return contactRepository.findById(id)
            .map(existingContact -> {
                if (partialContact.getNome() != null) {
                    existingContact.setNome(partialContact.getNome());
                }
                if (partialContact.getEmail() != null) {
                    existingContact.setEmail(partialContact.getEmail());
                }
                if (partialContact.getTelefone() != null) {
                    existingContact.setTelefone(partialContact.getTelefone());
                }
                
                Contact updatedContact = contactRepository.save(existingContact);
                return ResponseEntity.ok(updatedContact);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public void deleteContact(@PathVariable Long id) {
        contactRepository.deleteById(id);
    }

    /**
     * Obtém todos os endereços de um contato específico
     * Exemplo: GET /api/contacts/1/addresses
     * @param id ID do contato
     * @return Lista de endereços do contato
     */
    @GetMapping("/{id}/addresses")
    public ResponseEntity<List<Address>> getContactAddresses(@PathVariable Long id) {
        return contactRepository.findById(id)
            .map(contact -> ResponseEntity.ok(contact.getAddresses()))
            .orElse(ResponseEntity.notFound().build());
    }

}
