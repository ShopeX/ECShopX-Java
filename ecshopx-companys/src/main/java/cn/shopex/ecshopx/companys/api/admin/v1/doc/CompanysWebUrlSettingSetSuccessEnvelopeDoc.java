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
 * 仅 OpenAPI 文档；配置外部链接成功信封，对应
 * {@code ApiResult.ok(fourKeys)}：data 恒 4 键（mycoach/aftersales/classhour/arranged，归一后回显，缺失 null）。
 * 整键覆盖写 Redis webUrlSetting:{companyId}；序列化/写入异常吞掉仍返回 fourKeys。
 */
@Schema(name = "CompanysWebUrlSettingSetSuccessEnvelope")
public class CompanysWebUrlSettingSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后四键回显（恒 4 键，CompanysWebUrlSettingGetFourKeys）")
	public CompanysWebUrlSettingGetSuccessEnvelopeDoc.CompanysWebUrlSettingGetFourKeysDoc data;
}