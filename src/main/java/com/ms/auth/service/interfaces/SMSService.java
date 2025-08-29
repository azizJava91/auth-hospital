package com.ms.auth.service.interfaces;


public interface SMSService {
    void sendSms(Long userId);
    void sendInviteLinkSms(String phoneNumber, String inviteLink);
}
