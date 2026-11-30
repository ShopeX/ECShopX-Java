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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑POS账号请求体（{@code @FlexibleBody Map}，**仅 body 通道**，
 * 控制器未调用 query 合并）。证据：{@code PosStoreAccountWriteService.update}（:117-155）：
 * 仅读 updated/status/distributor_id/role/name/email/mobile 七键（containsKey 门控，均可选），
 * employee_no/password 等其余键忽略。
 * updated：乐观锁（非 null 且可解析为 int 时与库值比对，不一致 → 422 数据已变更，请刷新后重试）。
 * status：enabled/disabled/resigned（空白保留原值；非法 → 状态无效；离职 → 非离职 → 离职账号不可恢复）。
 * distributor_id：>0 整数（否则 请选择调入门店）；门店须存在且 JWT 有权。
 * role：store_manager/supervisor/clerk（否则 请选择新角色）。
 * name：空白归 ""，≤30 且仅中文/英文字母/数字；email/mobile：空白允许，非空须格式合法。
 */
@Schema(
		name = "CompanysPosAccountUpdateBody",
		description = "编辑POS账号请求体（仅 7 键生效，均可选，containsKey 门控；其余键忽略；仅 body 通道）")
public class CompanysPosAccountUpdateBodyDoc {

	@Schema(
			description = "乐观锁版本号（可选；上次详情的 updated 值；非 null 且可解析为 int 时与库值比对，"
					+ "不一致 → 422 数据已变更，请刷新后重试；不可解析/缺失跳过比对）",
			example = "1700086400")
	public Object updated;

	@Schema(
			description = "状态（可选；enabled 启用 / disabled 禁用 / resigned 离职；空白保留原值；"
					+ "非法 → 422 状态无效；**离职账号不可恢复**（resigned → 非 resigned → 422））",
			example = "enabled")
	public Object status;

	@Schema(
			description = "归属门店 id（可选；携带时须 >0 整数，否则 422 请选择调入门店；"
					+ "门店不存在/越公司 → 422 请选择调入门店；非 admin 须在 JWT distributor_ids 内，否则 403；"
					+ "缺失保留原值）",
			example = "10")
	public Object distributor_id;

	@Schema(description = "角色（可选；携带时须 store_manager 店长 / supervisor 督导 / clerk 店员，"
			+ "否则 422 请选择新角色；缺失保留原值）", example = "clerk")
	public Object role;

	@Schema(description = "姓名（可选；携带时 trim，空白归空串；≤30 字符且仅中文/英文字母/数字，"
			+ "否则 422 姓名不能超过30个字符 / 姓名仅支持中文、英文字母和数字）", example = "张三")
	public Object name;

	@Schema(description = "邮箱（可选；携带时 trim，空白允许；非空须邮箱格式，否则 422 邮箱格式不正确）",
			example = "zhangsan@example.com")
	public Object email;

	@Schema(description = "手机号（可选；携带时 trim，空白允许；非空须 ^1[3-9]\\d{9}$，否则 422 手机号格式不正确）",
			example = "13800138000")
	public Object mobile;
}