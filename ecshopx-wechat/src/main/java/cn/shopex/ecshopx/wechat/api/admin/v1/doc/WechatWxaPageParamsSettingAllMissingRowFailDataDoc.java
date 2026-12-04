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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存页面配置全集更新行不存在失败 data（message + status_code 422，无 code 键；HTTP 仍 200；ResourceException 走 resource=DINGO 缺省 422）。
 * 触发：config 行 id>0 但 selectById 无行，或行 company_id/template_name/page_name/version 与本次请求不一致（WeappSettingRepository.updateRowByIdWithSerializedParams）。
 */
@Schema(name = "WechatWxaPageParamsSettingAllMissingRowFailData")
public class WechatWxaPageParamsSettingAllMissingRowFailDataDoc {

	@Schema(description = "错误文案，固定 配置不存在", example = "配置不存在")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（resource=DINGO 缺省；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
