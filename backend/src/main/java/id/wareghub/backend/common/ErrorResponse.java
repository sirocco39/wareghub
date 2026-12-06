package id.wareghub.backend.common;

import java.util.Map;
import java.util.List;

public record ErrorResponse(Map<String, List<String>> errors) {}
