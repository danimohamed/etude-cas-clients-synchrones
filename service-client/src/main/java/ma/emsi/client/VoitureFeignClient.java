package ma.emsi.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "service-voiture")
public interface VoitureFeignClient {

    @GetMapping("/api/voitures/{id}")
    Map<String, Object> voiture(@PathVariable("id") Long id);
}