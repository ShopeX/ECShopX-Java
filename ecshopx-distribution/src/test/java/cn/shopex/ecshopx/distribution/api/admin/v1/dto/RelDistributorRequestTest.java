package cn.shopex.ecshopx.distribution.api.admin.v1.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class RelDistributorRequestTest {

	@Test
	void relDistributorDeserializesCountryCodeFromAdminRequestBody() throws Exception {
		String json = "{\"id\":[11,12],\"rel_distributor_id\":3,\"distributor_id\":1,\"country_code\":\"zh-CN\"}";

		RelDistributorRequest req = new ObjectMapper().readValue(json, RelDistributorRequest.class);

		assertThat(req.getId()).containsExactly(11L, 12L);
		assertThat(req.getRelDistributorId()).isEqualTo(3L);
		assertThat(req.getDistributorId()).isEqualTo(1L);
		assertThat(req.getCountryCode()).isEqualTo("zh-CN");
	}

	@Test
	void cancelRelDistributorDeserializesCountryCodeFromAdminRequestBody() throws Exception {
		String json = "{\"id\":[11],\"rel_distributor_id\":3,\"country_code\":\"zh-CN\"}";

		CancelRelDistributorRequest req = new ObjectMapper().readValue(json, CancelRelDistributorRequest.class);

		assertThat(req.getId()).containsExactly(11L);
		assertThat(req.getRelDistributorId()).isEqualTo(3L);
		assertThat(req.getCountryCode()).isEqualTo("zh-CN");
	}
}
