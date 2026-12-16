package com.parabank.models.response;

public class LoanResponse {

        private String responseDate;
        private String loanProviderName;
        private boolean approved;
        private String message;
        private Long accountId;

        // Required by Jackson (used by REST Assured when deserializing)
        public LoanResponse() {
        }

        public String getResponseDate() {
            return responseDate;
        }

        public void setResponseDate(String responseDate) {
            this.responseDate = responseDate;
        }

        public String getLoanProviderName() {
            return loanProviderName;
        }

        public void setLoanProviderName(String loanProviderName) {
            this.loanProviderName = loanProviderName;
        }

        public boolean isApproved() {
            return approved;
        }

        public void setApproved(boolean approved) {
            this.approved = approved;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public long getAccountId() {
            return accountId;
        }

        public void setAccountId(Long accountId) {
            this.accountId = accountId;
        }

        @Override
        public String toString() {
            return "LoanResponse{" +
                    "responseDate='" + responseDate + '\'' +
                    ", loanProviderName='" + loanProviderName + '\'' +
                    ", approved=" + approved +
                    ", message='" + message + '\'' +
                    ", accountId=" + accountId +
                    '}';
        }
}
