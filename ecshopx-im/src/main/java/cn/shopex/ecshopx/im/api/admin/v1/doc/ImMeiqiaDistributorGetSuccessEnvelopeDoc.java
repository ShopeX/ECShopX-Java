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

package cn.shopex.ecshopx.im.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取店铺美洽客服配置成功信封（标准 ApiResult，im admin ImController.getDistributorMeiQiaSetting）。
 * 证据：{@code MeiqiaConfigService.getDistributorMeiQia}——**data 双形态**：
 * 店铺配置存在（Redis im:meiqia:distributor:{companyId}:{path 前导数字}）→ 存储 JSON 透传 + meiqia_url 修补
 * （非 map → 默认 6 键；map → 各值 String.valueOf trim、null → ""，固定 6 键 putIfAbsent；其余存储键保留），
 * 保存端点仅写 channel/meiqia_url 两键（见 ImMeiqiaDistributorRow）；
 * 店铺配置缺失/解析失败 → **公司配置兜底**（getInfo 4 键，见 ImMeiqiaGetData）。
 * 前置：公司 is_distributor_open 须为 true（否则包装 422「未开启店铺独立客服」）。
 */
@Schema(name = "ImMeiqiaDistributorGetSuccessEnvelope")
public class ImMeiqiaDistributorGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "店铺配置（2 键）或公司配置兜底（4 键）",
			oneOf = {
				ImMeiqiaDistributorRowDoc.class,
				ImMeiqiaGetSuccessEnvelopeDoc.ImMeiqiaGetDataDoc.class
			})
	public Object data;

	@Schema(name = "ImMeiqiaDistributorRow", description = "店铺美洽配置（保存端点写入 channel/meiqia_url 两键；其余存储键透传）")
	public static class ImMeiqiaDistributorRowDoc {

		@Schema(description = "客服渠道（存储值透传；single/multi）", example = "single")
		public String channel;

		@Schema(description = "各端客服链接（固定 6 键补齐；值 trim、null → \"\"；其余存储键保留）")
		public ImMeiqiaGetSuccessEnvelopeDoc.ImMeiqiaUrlDoc meiqia_url;
	}
}