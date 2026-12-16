package it.pagopa.pn.deliverypushvalidator.dto.campaign;

import jakarta.validation.Valid;
import lombok.*;

import java.util.List;

@EqualsAndHashCode
@ToString
@Getter
@Setter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class WorkflowInt {
    private String workflowId;
    private Boolean stopOnViewed;
    private Boolean stopOnPaid;

    @Valid
    private List<WorkflowEntity> steps;
}

