package br.ifsp.contacts.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ifsp.contacts.model.Address;
import br.ifsp.contacts.model.Contact;
import br.ifsp.contacts.repository.AddressRepository;
import br.ifsp.contacts.repository.ContactRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {
    
    @Autowired
    private AddressRepository addressRepository;
    
    @Autowired
    private ContactRepository contactRepository;

    /**
     * Obtém todos os endereços
     */
    @GetMapping
    public List<Address> getAllAddresses() {
        return addressRepository.findAll();
    }

    /**
     * Obtém um endereço específico pelo ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Address> getAddressById(@PathVariable Long id) {
        return addressRepository.findById(id)
            .map(address -> ResponseEntity.ok().body(address))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Cria um novo endereço para um contato específico
     * Body deve conter: rua, cidade, estado, cep, contactId
     */
    @PostMapping
    public ResponseEntity<Address> createAddress(@Valid @RequestBody AddressRequest addressRequest) {
        return contactRepository.findById(addressRequest.getContactId())
            .map(contact -> {
                Address address = new Address(
                    addressRequest.getRua(),
                    addressRequest.getCidade(),
                    addressRequest.getEstado(),
                    addressRequest.getCep(),
                    contact
                );
                Address savedAddress = addressRepository.save(address);
                return ResponseEntity.ok(savedAddress);
            })
            .orElse(ResponseEntity.badRequest().build());
    }

    /**
     * Atualiza um endereço existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<Address> updateAddress(@PathVariable Long id, @Valid @RequestBody AddressRequest addressRequest) {
        return addressRepository.findById(id)
            .map(existingAddress -> {
                existingAddress.setRua(addressRequest.getRua());
                existingAddress.setCidade(addressRequest.getCidade());
                existingAddress.setEstado(addressRequest.getEstado());
                existingAddress.setCep(addressRequest.getCep());
                
                Address updatedAddress = addressRepository.save(existingAddress);
                return ResponseEntity.ok(updatedAddress);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Remove um endereço
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAddress(@PathVariable Long id) {
        return addressRepository.findById(id)
            .map(address -> {
                addressRepository.delete(address);
                return ResponseEntity.ok().build();
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Classe interna para receber dados de endereço na requisição
     * Adicionando validações na classe AddressRequest
     */
    public static class AddressRequest {
        @NotBlank(message = "A rua não pode estar vazia")
        private String rua;
        
        @NotBlank(message = "A cidade não pode estar vazia")
        private String cidade;
        
        @NotBlank(message = "O estado não pode estar vazio")
        private String estado;
        
        @NotBlank(message = "O CEP não pode estar vazio")
        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "O CEP deve ter o formato 12345-678 ou 12345678")
        private String cep;
        
        @NotNull(message = "O ID do contato é obrigatório")
        private Long contactId;

        // Getters e Setters
        public String getRua() { return rua; }
        public void setRua(String rua) { this.rua = rua; }
        
        public String getCidade() { return cidade; }
        public void setCidade(String cidade) { this.cidade = cidade; }
        
        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }
        
        public String getCep() { return cep; }
        public void setCep(String cep) { this.cep = cep; }
        
        public Long getContactId() { return contactId; }
        public void setContactId(Long contactId) { this.contactId = contactId; }
    }
}
