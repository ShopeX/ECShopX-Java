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
 * 仅 OpenAPI 文档；获取 im（美洽）配置成功信封（标准 ApiResult，im admin ImController.meiqiaInfo）。
 * 证据：{@code MeiqiaConfigService.getInfo}——Redis im:meiqia:{companyId}；空/解析失败/null → 默认
 * {channel:"single",meiqia_url:{common/wxapp/h5/app/aliapp/pc:""},is_open:false,is_distributor_open:false}；
 * 命中 → {@code normalizeInfo}：meiqia_url 非 map → 默认 6 键；map → 固定 6 键（null → ""，trim）；
 * is_open/is_distributor_open 缺失/null → false，否则布尔归一（Boolean TRUE 或字符串严格 "true" → true）；channel 存储值透传。
 */
@Schema(name = "ImMeiqiaGetSuccessEnvelope")
public class ImMeiqiaGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "美洽配置")
	public ImMeiqiaGetDataDoc data;

	@Schema(name = "ImMeiqiaGetData")
	public static class ImMeiqiaGetDataDoc {

		@Schema(description = "客服渠道（存储值透传；无配置默认 single；保存端点写入 single/multi）", example = "single")
		public String channel;

		@Schema(description = "各端客服链接（固定 6 键；null → \"\"，trim）")
		public ImMeiqiaUrlDoc meiqia_url;

		@Schema(description = "开启状态（布尔归一；缺失/null → false）", example = "false")
		public Boolean is_open;

		@Schema(description = "店铺独立客服开关（布尔归一；缺失/null → false）", example = "false")
		public Boolean is_distributor_open;
	}

	@Schema(name = "ImMeiqiaUrl", description = "各端美洽客服链接（6 键字符串）")
	public static class ImMeiqiaUrlDoc {

		@Schema(description = "通用链接（null → \"\"）", example = "")
		public String common;

		@Schema(description = "微信小程序链接（null → \"\"）", example = "")
		public String wxapp;

		@Schema(description = "H5 链接（null → \"\"）", example = "")
		public String h5;

		@Schema(description = "APP 链接（null → \"\"）", example = "")
		public String app;

		@Schema(description = "支付宝小程序链接（null → \"\"）", example = "")
		public String aliapp;

		@Schema(description = "PC 链接（null → \"\"）", example = "")
		public String pc;
	}
}