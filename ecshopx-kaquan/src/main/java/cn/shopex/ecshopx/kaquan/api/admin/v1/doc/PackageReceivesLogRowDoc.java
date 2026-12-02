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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；卡券包领取日志 list 行（PackageController.getPackageReceivesLog）。
 * 证据：{@code PackageReceivesLogQueryService.getReceivesLog}——固定 5 键 user_id/receive_type/receive_time/username/mobile；
 * 查询 kaquan_card_package_receive（company_id+package_id+receive_status=2，receive_time DESC）；
 * username 取 MembersInfo.username（缺失 → ""）；mobile 取 Members.mobile AES 解密（空白回退 region_mobile，再缺 → ""）；
 * x-datapass-block truthy 时 username 经 maskTruename（(n-1)×*+末字符）、mobile 经 maskMobile（前3位+******+第10位起）。
 */
@Schema(name = "PackageReceivesLogRow", description = "领取日志行（固定 5 键）")
public class PackageReceivesLogRowDoc {

	@Schema(description = "领取用户 ID（库值可为 null）", nullable = true, example = "1001")
	public Long user_id;

	@Schema(
			description =
					"领取方式文案（库 receive_type 翻译）：template → 模板领取送优惠券包 / grade → 等级会员送优惠券包 /"
							+ " vip_grade → 购买会员送优惠券包 / 其他或空白 → 未知",
			example = "模板领取送优惠券包")
	public String receive_type;

	@Schema(
			description = "领取时间（epoch 秒 → yyyy-MM-dd HH:mm:ss，系统时区；null/≤0 → 空串）",
			example = "2026-06-08 12:00:00")
	public String receive_time;

	@Schema(
			description = "会员姓名（MembersInfo.username，缺失 → 空串；datapass truthy 时 (n-1)×*+末字符脱敏，单字符原样）",
			example = "张三")
	public String username;

	@Schema(
			description =
					"手机号（Members.mobile AES 解密明文，空白回退 region_mobile，缺失 → 空串；"
							+ "datapass truthy 时脱敏：长度<3 → 原值+******，3~9 → 前3位+******，>9 → 前3位+******+第10位起）",
			example = "13800138000")
	public String mobile;
}