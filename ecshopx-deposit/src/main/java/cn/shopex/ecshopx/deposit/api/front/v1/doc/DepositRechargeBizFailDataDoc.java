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


package cn.shopex.ecshopx.deposit.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；充值业务失败 data（HTTP 200 嵌入 422，ResourceException → DINGO，无 code 键）。文案：商户ID必填 / 用户ID必填（claims 缺陷）/ 请填写正确的充值金额（total_fee 缺失/非法/≤0）/ 默认货币初始化失败（getCur 插入后仍无行）/ 添加失败（insert 后 selectById 无行）。
 */
@Schema(name = "DepositRechargeBizFailData")
public class DepositRechargeBizFailDataDoc {

	@Schema(description = "错误文案（五种固定）", example = "请填写正确的充值金额")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
