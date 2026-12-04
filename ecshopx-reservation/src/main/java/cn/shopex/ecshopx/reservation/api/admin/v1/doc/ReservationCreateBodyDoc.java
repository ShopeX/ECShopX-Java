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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商家主动占用资源位请求体（@FlexibleBody(required=false) Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。必填校验文案以「，」连接（末尾带「，」）一次性抛出。
 */
@Schema(name = "ReservationCreateBody")
public class ReservationCreateBodyDoc {

	@Schema(description = "门店 ID（**必填非空**；缺失 → 422「门店必选，」；非数字 → NumberFormatException 真实 500；"
			+ "门店查无/跨公司 → 422「您预约的门店不存在」；expired_at 空/已过 → 422「该门店已经过期无法预约」）",
			example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object shopId;

	@Schema(description = "资源位 ID（**必填非空**；缺失 → 422「资源位数据必填，」；预约模式=1 时校验分配（无资源 → 422「没有可预约的资源」）；非数字 → 真实 500）",
			example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object resourceLevelId;

	@Schema(description = "预约日（**必填**；yyyy-MM-dd 或 Unix 秒（系统时区归一 yyyy-MM-dd）；缺失/均非法 → 422「日期必填」/校验批「日期必填，」）",
			example = "2026-12-10", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object dateDay;

	@Schema(description = "时段起（**必填**；H:mm/HH:mm/H:m/HH:m；缺失 → 422「时段必选，」；格式非法 → 422「时段必选」；与日期合成 to_shop_time（系统时区））",
			example = "10:00", requiredMode = Schema.RequiredMode.REQUIRED)
	public String beginTime;

	@Schema(description = "操作类型（**必填非空**；缺失 → 422「操作类型必填，」；**user=代客预约 → status=success 且 mobile/rightsId 必填**；其他值 → status=system 商家占用）",
			example = "system", requiredMode = Schema.RequiredMode.REQUIRED)
	public String instead;

	@Schema(description = "手机号（**instead=user 必填**；缺失 → 422「代客预约时，手机号必填，」；空白落库前剔除）", example = "13800138000")
	public String mobile;

	@Schema(description = "预约项目/权益 ID（**instead=user 必填**；缺失 → 422「代客预约时,预约项目必填，」；模式=1 校验项目有效/次数上限；空白 → null 落库）", example = "8")
	public Object rightsId;

	@Schema(description = "时段止（可选；空白剔除；仅落库展示，不参与占用计算）", example = "11:00")
	public String endTime;

	@Schema(description = "门店名快照（可选；空白剔除）", example = "示例门店")
	public String shopName;

	@Schema(description = "资源位名快照（可选；空白剔除）", example = "包厢A")
	public String resourceLevelName;

	@Schema(description = "标签 ID（可选；空白 → null；非数字 → 真实 500）", example = "2")
	public Object labelId;

	@Schema(description = "标签名快照（可选；空白剔除）", example = "VIP")
	public String labelName;

	@Schema(description = "权益名快照（可选；空白剔除）", example = "瑜伽课")
	public String rightsName;

	@Schema(description = "会员名（可选；空白剔除）", example = "张三")
	public String userName;

	@Schema(description = "性别（可选整数，缺省 0；非数字 → 真实 500）", example = "1")
	public Object sex;

	@Schema(description = "会员用户 ID（可选；空白剔除；非数字 → 422「用户id格式错误」）", example = "1001")
	public Object userId;
}
