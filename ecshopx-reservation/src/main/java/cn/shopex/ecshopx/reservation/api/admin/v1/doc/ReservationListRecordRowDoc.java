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
 * 仅 OpenAPI 文档；预约记录行（reservationRecordToMap，恒 22 键；驼峰命名）。类型证据 ReservationRecord 域。
 * status 取值 system/success/not_to_shop/to_the_shop（查询 IN 限定）；agreementDate/toShopTime 为日 0 点纪元秒（Integer）；
 * beginTime/endTime 为时间段字符串；**mobile/userName 明文（本端点无 @DataPass）**。
 */
@Schema(name = "ReservationListRecordRow")
public class ReservationListRecordRowDoc {

	@Schema(description = "记录 ID", example = "1")
	public Long recordId;

	@Schema(description = "公司 ID", example = "1")
	public Long companyId;

	@Schema(description = "门店 ID（可 null=平台资源位）", example = "5")
	public Long shopId;

	@Schema(description = "门店名快照", example = "示例门店")
	public String shopName;

	@Schema(description = "预约日（当日 0 点 Unix 秒，系统时区）", example = "1765296000")
	public Integer agreementDate;

	@Schema(description = "到店时间（Unix 秒，可 null）", example = "1765332000")
	public Integer toShopTime;

	@Schema(description = "时间段起（字符串，如 10:00）", example = "10:00")
	public String beginTime;

	@Schema(description = "时间段止（字符串，如 11:00）", example = "11:00")
	public String endTime;

	@Schema(description = "状态（system/success/not_to_shop/to_the_shop）", example = "success")
	public String status;

	@Schema(description = "预约人数（缺省 1）", example = "2")
	public Integer num;

	@Schema(description = "会员用户 ID（可 null）", example = "1001")
	public Long userId;

	@Schema(description = "会员名（明文）", example = "张三")
	public String userName;

	@Schema(description = "性别（Integer，可 null）", example = "1")
	public Integer sex;

	@Schema(description = "手机号（**明文**，本端点无脱敏）", example = "13800138000")
	public String mobile;

	@Schema(description = "资源位 ID（可 null）", example = "3")
	public Long resourceLevelId;

	@Schema(description = "资源位名快照", example = "包厢A")
	public String resourceLevelName;

	@Schema(description = "权益 ID（可 null）", example = "0")
	public Long rightsId;

	@Schema(description = "权益名快照", example = "")
	public String rightsName;

	@Schema(description = "标签 ID（可 null）", example = "0")
	public Long labelId;

	@Schema(description = "标签名快照", example = "")
	public String labelName;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;
}
