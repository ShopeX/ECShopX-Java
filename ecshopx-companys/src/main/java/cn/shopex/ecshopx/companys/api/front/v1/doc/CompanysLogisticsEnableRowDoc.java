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
 * 仅 OpenAPI 文档；启用物流行（恒 2 键 corp_code/corp_name；末尾恒追加 {OTHER,其他}）。
 */
@Schema(name = "CompanysLogisticsEnableRow")
public class CompanysLogisticsEnableRowDoc {

	@Schema(description = "物流公司编码（末行恒 OTHER）", example = "SF")
	public String corp_code;

	@Schema(description = "物流公司名（末行恒 其他）", example = "顺丰")
	public String corp_name;
}
