package com.ms.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InviteResponse {
    private String invitedBy;
    private String inviterRole;
    private String invitedPhoneNumber;
    private String invitedRole;
    private String message;
}