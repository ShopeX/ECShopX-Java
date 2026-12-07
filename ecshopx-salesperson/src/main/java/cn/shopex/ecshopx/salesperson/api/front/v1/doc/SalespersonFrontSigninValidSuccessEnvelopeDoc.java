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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；签到校验成功信封（salesperson front
 * SalespersonController.validSignin → SalespersonSigninValidService.validSignin）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", data)} —— **只有 data，无外层 code/msg**；
 * **data 内部自带 status 与 msg**（轮询状态与提示文案）。
 *
 * <p>**status 取值与文案**（读 Redis {@code salesperson:signin:{token}} 载荷）：
 * <ul>
 *   <li>0 等待扫码 / 1 扫描成功 / 3 取消确认 / 6 签退成功 / 7 验证错误</li>
 *   <li>**4 验证过期** —— now &gt; exp 且载荷 status 仍为 0</li>
 *   <li>**5 二维码信息出错** —— Redis 无值/空、JSON 非法、status 或 exp 非整数、未知 status</li>
 *   <li>**2 签到成功** —— 另加 **salesperson**（导购对象或 []）与 **distributor**（店铺行或 []）</li>
 * </ul>
 *
 * <p>副作用：无（只读 Redis + 只读 SELECT）。
 */
@Schema(
		name = "SalespersonFrontSigninValidSuccessEnvelope",
		description = "签到校验成功信封（**外层只有 data**；data 含 status/msg，status=2 时另加 salesperson/distributor）")
public class SalespersonFrontSigninValidSuccessEnvelopeDoc {

	@Schema(description = "轮询结果")
	public SalespersonFrontSigninValidDataDoc data;

	@Schema(name = "SalespersonFrontSigninValidData", description = "签到校验结果（2 键，status=2 时 4 键）")
	public static class SalespersonFrontSigninValidDataDoc {

		@Schema(
				description = "轮询状态：0 等待扫码 / 1 扫描成功 / 2 签到成功 / 3 取消确认 / 4 验证过期 / "
						+ "5 二维码信息出错 / 6 签退成功 / 7 验证错误",
				example = "2",
				allowableValues = {"0", "1", "2", "3", "4", "5", "6", "7"})
		public Integer status;

		@Schema(
				description = "提示文案（与 status 一一对应）",
				example = "签到成功",
				allowableValues = {"等待扫码", "扫描成功", "签到成功", "取消确认", "验证过期", "二维码信息出错", "签退成功", "验证错误"})
		public String msg;

		@Schema(
				description = "**条件键（仅 status=2）**：导购员对象（上限 27 键）；**查无时为空数组 []**",
				oneOf = {SalespersonFrontSigninValidSalespersonDoc.class, List.class})
		public Object salesperson;

		@Schema(
				description = "**条件键（仅 status=2）**：店铺行（DistributorListRowFormatService.formatStoreRow，"
						+ "键集见 DistributionAdminListRow 的 toApiRow 基础键 + 格式化增补）；"
						+ "**解析不到时为空数组 []**（解析含默认店/自营主店回落）",
				oneOf = {
					cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAdminListRowDoc.class,
					List.class
				})
		public Object distributor;
	}
}