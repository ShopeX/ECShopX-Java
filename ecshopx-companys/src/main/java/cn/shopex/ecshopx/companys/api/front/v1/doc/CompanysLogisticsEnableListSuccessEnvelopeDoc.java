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
 * 仅 OpenAPI 文档；启用物流列表成功信封（标准 ApiResult；**data 直接为行数组**）。
 * 本租户 company_rel_logistics 全量（select 仅 corp_code/corp_name）；pageSize>0 分页否则全量；**末尾恒追加 {corp_code:OTHER,corp_name:其他}（空租户也有 1 行）**。类级 @FrontNoAuth（security=[]）。只读。
 */
@Schema(name = "CompanysLogisticsEnableListSuccessEnvelope")
public class CompanysLogisticsEnableListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "物流行数组（末行恒 OTHER/其他）")
	public java.util.List<CompanysLogisticsEnableRowDoc> data;
}
