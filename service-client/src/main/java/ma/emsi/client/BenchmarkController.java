package ma.emsi.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
class HttpConfig {
    @Bean
    @LoadBalanced
    RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    @LoadBalanced
    WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}

@RestController
@RequestMapping("/api/benchmark")
public class BenchmarkController {

    private final RestTemplate restTemplate;
    private final WebClient.Builder webClientBuilder;
    private final VoitureFeignClient feign;

    public BenchmarkController(RestTemplate restTemplate, WebClient.Builder builder, VoitureFeignClient feign) {
        this.restTemplate = restTemplate;
        this.webClientBuilder = builder;
        this.feign = feign;
    }

    private Map<String, Object> restTemplateCall(Long id) {
        return restTemplate.getForObject("http://service-voiture/api/voitures/" + id, Map.class);
    }

    private Map<String, Object> feignCall(Long id) {
        return feign.voiture(id);
    }

    private Map<String, Object> webClientCall(Long id) {
        return webClientBuilder.build()
                .get()
                .uri("http://service-voiture/api/voitures/" + id)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    @GetMapping("/{mode}/{id}")
    public Map<String, Object> one(@PathVariable String mode, @PathVariable Long id) {
        long start = System.nanoTime();
        Map<String, Object> body = switch (mode) {
            case "resttemplate" -> restTemplateCall(id);
            case "feign" -> feignCall(id);
            case "webclient" -> webClientCall(id);
            default -> throw new IllegalArgumentException("mode inconnu : " + mode);
        };
        double ms = (System.nanoTime() - start) / 1_000_000.0;
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mode", mode);
        result.put("latencyMs", Math.round(ms * 100) / 100.0);
        result.put("response", body);
        return result;
    }

    @GetMapping("/compare/{mode}")
    public Map<String, Object> compare(@PathVariable String mode) {
        List<Double> latencies = new ArrayList<>();
        Object last = null;
        for (int i = 0; i < 20; i++) {
            long start = System.nanoTime();
            last = switch (mode) {
                case "resttemplate" -> restTemplateCall((long) i);
                case "feign" -> feignCall((long) i);
                case "webclient" -> webClientCall((long) i);
                default -> throw new IllegalArgumentException("mode inconnu");
            };
            latencies.add((System.nanoTime() - start) / 1_000_000.0);
        }
        double avg = latencies.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double min = latencies.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = latencies.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mode", mode);
        result.put("calls", latencies.size());
        result.put("averageMs", Math.round(avg * 100) / 100.0);
        result.put("minMs", Math.round(min * 100) / 100.0);
        result.put("maxMs", Math.round(max * 100) / 100.0);
        result.put("sample", last);
        return result;
    }
}