/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取卡券包详情成功信封（标准 ApiResult，PackageController.getDetails）。
 * data 固定 7 键：package_id/company_id/title/package_describe/limit_count/get_num/discount_cards；
 * title/package_describe 经 country_code 多语言覆盖；discount_cards 为包内券行（无券时空数组）。
 * 包查无（row_status=1）→ Resource「未找到该卡券包信息」。只读。
 */
@Schema(name = "PackageDetailsSuccessEnvelope")
public class PackageDetailsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "券包详情")
	public PackageDetailsDataDoc data;

	@Schema(name = "PackageDetailsData")
	public static class PackageDetailsDataDoc {

		@Schema(description = "券包 ID（整型）", example = "1")
		public Integer package_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "券包标题；country_code 多语言覆盖", example = "新人券包")
		public String title;

		@Schema(description = "券包描述；country_code 多语言覆盖", example = "注册即送")
		public String package_describe;

		@Schema(description = "限领次数（null → 0）", example = "1")
		public Integer limit_count;

		@Schema(description = "已领取数量（null → 0）", example = "0")
		public Integer get_num;

		@Schema(description = "包内卡券行（无券时空数组）")
		public List<PackageDetailsRowDoc> discount_cards;
	}
}