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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；活动 data 业务失败 data（HTTP 200 嵌入 422，ResourceException → DINGO，无 code 键）。文案：活动ID必填 / 企业ID必填（缺失）/ 公司ID必填 / 商品ID必填 / 活动不存在 / 企业不参与该活动 / 商品不存在 / 商品详情数据不完整 / 默认货币初始化失败 / 企业额度配置缺失类文案（requirePerCapitaLimitfee/requireEnterpriseConfig）。
 */
@Schema(name = "EmployeeActivityBizFailData")
public class EmployeeActivityBizFailDataDoc {

	@Schema(description = "错误文案", example = "活动不存在")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
