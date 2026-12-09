package cn.shopex.ecshopx.companys.service.operator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OperatorTemporaryPlainPasswordTest {

	@Test
	void generate_matchesDealerCharsetAndLength() {
		String plain = OperatorTemporaryPlainPassword.generate();
		assertEquals(12, plain.length());
		assertTrue(OperatorTemporaryPlainPassword.usesDealerCharset(plain));
	}
}
