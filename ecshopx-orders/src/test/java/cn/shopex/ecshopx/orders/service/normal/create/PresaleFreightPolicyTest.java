package cn.shopex.ecshopx.orders.service.normal.create;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** ECX-10829 / F-208 预售节点运费口径。 */
class PresaleFreightPolicyTest {

	/** AC-001/边界：定金预售配送——定金节点 0，尾款节点收全额运费（不得定金阶段重复收）。 */
	@Test
	void depositExpressPutsFreightOnTailNodeOnly() {
		int[] r = PresaleFreightPolicy.nodeFreight("deposit", "express", 800);
		assertThat(r).containsExactly(0, 800);
	}

	/** 全款预售配送：运费落全款节点。 */
	@Test
	void fullExpressPutsFreightOnFullNode() {
		int[] r = PresaleFreightPolicy.nodeFreight("full", "express", 800);
		assertThat(r).containsExactly(800);
	}

	/** AC-002：自提免配送运费（全部节点 0）。 */
	@Test
	void zitiFreightIsZeroForAllNodes() {
		assertThat(PresaleFreightPolicy.nodeFreight("deposit", "ziti", 800)).containsExactly(0, 0);
		assertThat(PresaleFreightPolicy.nodeFreight("full", "ziti", 800)).containsExactly(0);
	}

	/** 负数运费防御为 0；null 履约方式按快递。 */
	@Test
	void negativeFreightClampedAndNullDeliveryDefaultsExpress() {
		assertThat(PresaleFreightPolicy.nodeFreight("deposit", "express", -5)).containsExactly(0, 0);
		assertThat(PresaleFreightPolicy.nodeFreight("full", null, 600)).containsExactly(600);
	}
}
