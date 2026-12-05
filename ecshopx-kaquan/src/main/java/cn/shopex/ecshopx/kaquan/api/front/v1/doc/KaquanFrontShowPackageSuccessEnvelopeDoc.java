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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 券包弹窗展示成功信封（标准 ApiResult，front UserDiscountController.showCardPackage）。
 * 证据：{@code PackageReceivesShowCardPackageService.showCardPackage}——data 恒 2 键：
 * receive_record_list（领取记录 8 键：receive_id/package_id Integer、receive_type、receive_status 字符串、front_show、
 * receive_time **yyyy-MM-dd HH:mm:ss**、success_count、receive_card_list 21 键券行）+ all_card_list（全部券行平铺）。
 * 查询：front_show=0 且 receive_type 匹配且 receive_status IN (1,2) 的领取记录；无记录/无明细 → 两键 []。
 * **副作用：查询命中后 UPDATE front_show=1（一次性弹窗，重复调用返回空）**；明细券模板缺失 → 422 卡券数据异常，请稍后重试。
 */
@Schema(name = "KaquanFrontShowPackageSuccessEnvelope")
public class KaquanFrontShowPackageSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "弹窗数据（2 键；无未展示记录时均 []）")
	public KaquanFrontShowPackageDataDoc data;

	@Schema(name = "KaquanFrontShowPackageData")
	public static class KaquanFrontShowPackageDataDoc {

		@ArraySchema(arraySchema = @Schema(description = "领取记录列表（8 键）"),
				schema = @Schema(implementation = ReceiveRecordDoc.class))
		public List<ReceiveRecordDoc> receive_record_list;

		@ArraySchema(arraySchema = @Schema(description = "全部券行平铺（21 键；与各记录 receive_card_list 同源）"),
				schema = @Schema(implementation = KaquanFrontPackageShowCardDoc.class))
		public List<KaquanFrontPackageShowCardDoc> all_card_list;
	}

	@Schema(name = "KaquanFrontPackageReceiveRecord", description = "券包领取记录 8 键")
	public static class ReceiveRecordDoc {

		@Schema(description = "领取记录 ID（Integer）", example = "10")
		public Integer receive_id;

		@Schema(description = "券包 ID（Integer）", example = "5")
		public Integer package_id;

		@Schema(description = "领取类型（template/grade/vip_grade）", example = "template")
		public String receive_type;

		@Schema(description = "领取状态（in_progress/success；本查询仅 1/2）", example = "success")
		public String receive_status;

		@Schema(description = "前台展示标记（本查询恒 0，响应后已被置 1）", example = "0")
		public Integer front_show;

		@Schema(description = "领取时间（yyyy-MM-dd HH:mm:ss，系统时区；null → epoch 0 格式化）", example = "2026-12-06 10:00:00")
		public String receive_time;

		@Schema(description = "成功发放数（null → 0）", example = "2")
		public Integer success_count;

		@ArraySchema(arraySchema = @Schema(description = "本次领取券行列表（21 键）"),
				schema = @Schema(implementation = KaquanFrontPackageShowCardDoc.class))
		public List<KaquanFrontPackageShowCardDoc> receive_card_list;
	}
}