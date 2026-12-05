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
 * 仅 OpenAPI 文档；邀请码失败 data（HTTP 200 嵌入 422，ResourceException → DINGO，无 code 键）。文案：活动ID必填 / 企业ID必填（controller）/ 活动不存在 / 企业不参与该活动 / 活动不可以邀请亲友（if_relative_join 非 true）/ 只有员工可以邀请（无启用员工行）/ 已达到邀请上限（已邀亲友数 ≥ invite_limit，limit 缺省 0 恒拒）/ 邀请码生成失败，请重试（5 万次碰撞）。
 */
@Schema(name = "EmployeeInviteCodeFailData")
public class EmployeeInviteCodeFailDataDoc {

	@Schema(description = "错误文案", example = "已达到邀请上限")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
