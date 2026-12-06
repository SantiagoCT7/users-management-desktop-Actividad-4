package com.jcaa.usersmanagement.infrastructure.adapter.email;

public record SmtpConfig(
    String host, int port, String username, String password, String fromAddress, String fromName)
{

  /** The generated toString never prints the SMTP password. */
  @Override
  public String toString() {
    return "SmtpConfig[host=" + host + ", port=" + port + ", username=" + username
        + ", password=****, fromAddress=" + fromAddress + ", fromName=" + fromName + "]";
  }
}
