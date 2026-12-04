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
 * 仅 OpenAPI 文档；评价状态 data（Redis TradeRateSetting:{companyId} JSON 对象**全量透传**；固定可证键 rate_status〔写入分支唯一键〕；无值/数组/非对象/非法 JSON → 仅 {rate_status:false}）。
 */
@Schema(name = "CompanysFrontRateStatusData")
public class CompanysFrontRateStatusDataDoc {

	@Schema(description = "评价开关（写入分支恒 Boolean；历史 JSON 原值可能其他类型；缺省 false）", example = "false")
	public Object rate_status;
}
