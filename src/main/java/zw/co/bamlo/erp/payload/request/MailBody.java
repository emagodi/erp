package zw.co.bamlo.erp.payload.request;

import lombok.Builder;

@Builder
public record MailBody(String to, String subject, String text){

}
