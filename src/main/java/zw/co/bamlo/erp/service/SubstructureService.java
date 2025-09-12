package zw.co.bamlo.erp.service;

import zw.co.bamlo.erp.payload.request.SubstructureRequest;
import zw.co.bamlo.erp.payload.response.SubstructureResponse;

public interface SubstructureService {
    SubstructureResponse createSubstructure(SubstructureRequest request);
    SubstructureResponse updateSubstructure(Long id, SubstructureRequest request);
    SubstructureResponse getSubstructureById(Long id);
    void deleteSubstructureById(Long id);
}
