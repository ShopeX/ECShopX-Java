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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；恢复表单模板成功信封（标准 ApiResult，FormTemplateCreateService.restoreData）。
 * data 双形态：成功 → 恒 1 键 {status:true}；**id null/空串/字符串 0 → 空数组 []（不报错）**。
 * 副作用（@Transactional）：UPDATE form_template SET status=1、updated=now（id+company 限定；0 行 → 422「数据不存在」）。POST 触发 @ShopLog。
 * @Activated(routeAlias="selfhelp.template.delete")（与 discard 共用别名）。
 */
@Schema(name = "SelfserviceFormTemplateRestoreSuccessEnvelope")
public class SelfserviceFormTemplateRestoreSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "成功 → {status:true}；id 空/0 → 空数组 []",
			oneOf = {SelfserviceFormTemplateRestoreDataDoc.class, java.util.List.class})
	public Object data;

	@Schema(name = "SelfserviceFormTemplateRestoreData")
	public static class SelfserviceFormTemplateRestoreDataDoc {

		@Schema(description = "恢复成功，恒 true", example = "true")
		public Boolean status;
	}
}
