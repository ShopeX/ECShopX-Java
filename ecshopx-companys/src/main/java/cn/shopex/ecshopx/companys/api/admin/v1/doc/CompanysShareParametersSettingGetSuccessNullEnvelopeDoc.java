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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取小程序分享参数设置成功信封（data:null 形态）。
 * 证据：{@code SettingController.getShareParametersSetting}（:3644-3649）：
 * {@code ShareParametersSettingRedisService.read} 返回 null（存储根非对象 / JSON 解析失败 /
 * convertValue null，:97-107）时，控制器手工构造 LinkedHashMap {code:200,msg:"success",data:null}
 * ——原始 Map 序列化**显式输出 data:null**（非 ApiResult NON_NULL 省略）。HTTP 仍 200。
 */
@Schema(
		name = "CompanysShareParametersSettingGetSuccessNullEnvelope",
		description = "存储损坏/根非对象时的成功信封（HTTP 200，data 显式为 null）")
public class CompanysShareParametersSettingGetSuccessNullEnvelopeDoc {

	@Schema(description = "业务码，固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "固定 null（存储根非对象/JSON 解析失败/convertValue null；显式输出，非省略）")
	public Object data;
}