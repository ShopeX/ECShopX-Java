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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；自助核销业务失败 data（ResourceException → 嵌入 422；HTTP 仍 200）。
 * 文案：订单不存在（路径前导数字 ≤0/无行/核销后重查无行）/ 只能核销自己跟团的订单（user_id 不匹配）/ 该订单已完成自提，请重新确认（ziti+order 均 DONE）/ 订单有未处理的取消申请，不能核销（cancel_status=WAIT_PROCESS）/ 此订单不存在！（writeoff 服务内重查）/ 订单状态已变更，无法核销（CAS ziti_status=PENDING 更新 0 行）。
 */
@Schema(name = "CommunityWriteoffBizFailData")
public class CommunityWriteoffBizFailDataDoc {

	@Schema(description = "错误文案（六种固定）", example = "只能核销自己跟团的订单")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
