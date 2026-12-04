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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；无店铺状态 data（Redis JSON 对象**全量透传** + nostores_status 规范化覆盖〔**仅字符串 true → true**，缺失/null/其他 → false〕；无值 → 仅 {nostores_status:false}）。
 */
@Schema(name = "CompanysNostoresStatusData")
public class CompanysNostoresStatusDataDoc {

	@Schema(description = "无店铺展示开关（恒写入；仅存储字符串 true → true）", example = "false")
	public Boolean nostores_status;
}
