package cl.hikeshop.dto;

import cl.hikeshop.model.Usuario;

// accessToken: se envia en cada peticion (dura 30 min)
// refreshToken: solo sirve para pedir un accessToken nuevo (dura 7 dias)
public record SesionResponse(String accessToken, String refreshToken, Usuario usuario) {
}
