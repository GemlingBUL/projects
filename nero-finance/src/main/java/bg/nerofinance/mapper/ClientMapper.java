package bg.nerofinance.mapper;

import bg.nerofinance.dto.ClientRequest;
import bg.nerofinance.dto.ClientResponse;
import bg.nerofinance.entity.Client;
import org.springframework.stereotype.Component;

/** Превръща Client <-> DTO. Така Entity класовете никога не излизат директно през API-то. */
@Component
public class ClientMapper {

    public Client toEntity(ClientRequest request) {
        return new Client(
                request.firstName().trim(),
                request.lastName().trim(),
                normalizePhone(request.phone()),
                request.email(),
                request.monthlyIncome());
    }

    public void updateEntity(Client client, ClientRequest request) {
        client.setFirstName(request.firstName().trim());
        client.setLastName(request.lastName().trim());
        client.setPhone(normalizePhone(request.phone()));
        client.setEmail(request.email());
        client.setMonthlyIncome(request.monthlyIncome());
    }

    public ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getFirstName(),
                client.getLastName(),
                client.getPhone(),
                client.getEmail(),
                client.getMonthlyIncome());
    }

    /** +359877988988 и 0877988988 са един и същ номер - пазим ги винаги във формат 08... */
    public static String normalizePhone(String phone) {
        String p = phone.trim();
        return p.startsWith("+359") ? "0" + p.substring(4) : p;
    }
}
