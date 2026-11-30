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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；获取分销基础配置成功信封（**标准 ApiResult**，{@code ApiResult.ok(...)}，
 * BasicConfigController:189/191）。data 双形态：配置存在 → 对象（恒 11 键，
 * {@code BasicConfigColumnNamesDataMapper.toColumnNamesData}）；不存在 → 空数组 []。
 * 类级 @DingoResponse unauthorized=true → 控制器 UnauthorizedException 走包装 401（code=401001）。
 */
@Schema(name = "DistributionBasicConfigGetSuccessEnvelope")
public class DistributionBasicConfigGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "分销基础配置（双形态：配置对象 11 键 或空数组 []）",
			oneOf = {ColumnNamesDataDoc.class, EmptyArrayDoc.class})
	public Object data;

	@Schema(name = "DistributionBasicConfigGetDataObject", description = "配置对象（恒 11 键）")
	public static class ColumnNamesDataDoc {

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "是否购买（Boolean，null 归 false）", example = "false")
		public Boolean is_buy;

		@Schema(description = "返利上限（null/0 → Integer 100；否则字符串）", example = "100")
		public Object limit_rebate;

		@Schema(description = "限制时间（String，可 null）")
		public String limit_time;

		@Schema(description = "退货姓名（可 null）")
		public String return_name;

		@Schema(description = "退货地址（可 null）")
		public String return_address;

		@Schema(description = "退货电话（可 null）")
		public String return_phone;

		@Schema(description = "是否个税（String，可 null）")
		public String is_income_tax;

		@Schema(description = "个税参数（String，可 null）")
		public String income_tax_params;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Long updated;
	}

	@Schema(name = "DistributionBasicConfigGetEmptyArray", description = "配置不存在时恒 []")
	public static class EmptyArrayDoc extends ArrayList<Object> {
		private static final long serialVersionUID = 1L;
	}
}