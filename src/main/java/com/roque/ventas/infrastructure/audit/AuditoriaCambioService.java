package com.roque.ventas.infrastructure.audit;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.roque.ventas.entity.AuditoriaCambio;
import com.roque.ventas.repository.AuditoriaCambioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditoriaCambioService {

	private final AuditoriaCambioRepository repo;

	public void registrar(String entidad, String username, String metodoHttp, String endpoint, Object antes,
			Object despues, String detalle) {

		AuditoriaCambio audit = AuditoriaCambio.builder().entidad(entidad).username(username).metodoHttp(metodoHttp)
				.endpoint(endpoint).fecha(LocalDateTime.now()).antes(antes != null ? toJson(antes) : null)
				.despues(despues != null ? toJson(despues) : null).detalle(detalle).build();

		repo.save(audit);
	}

	private String toJson(Object obj) {
	    try {
	        ObjectMapper mapper = new ObjectMapper();
	        mapper.registerModule(new JavaTimeModule());
	        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

	        return mapper.writeValueAsString(obj);
	    } catch (Exception e) {
	        return "Error serializando objeto";
	    }
	}
	
	public Object deepCopy(Object obj) {
	    try {
	        ObjectMapper mapper = new ObjectMapper();
	        mapper.registerModule(new JavaTimeModule());
	        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

	        String json = mapper.writeValueAsString(obj);
	        return mapper.readValue(json, Map.class);

	    } catch (Exception e) {
	        return "Error serializando objeto: " + e.getMessage();
	    }
	}


}
