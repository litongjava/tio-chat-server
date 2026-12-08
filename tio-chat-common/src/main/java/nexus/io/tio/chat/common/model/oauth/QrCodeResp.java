package nexus.io.tio.chat.common.model.oauth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QrCodeResp {
  private String qrId;
  private String deviceHash;
  private Long expireTime;
  private String ip;
}
