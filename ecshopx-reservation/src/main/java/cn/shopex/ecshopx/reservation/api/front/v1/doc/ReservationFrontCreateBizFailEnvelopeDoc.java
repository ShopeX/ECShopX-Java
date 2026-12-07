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

package cn.shopex.ecshopx.reservation.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；用户提交预约数据**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（全部为服务内硬编码，按校验顺序）：
 * <ul>
 *   <li>**门店必选** / **时段必选** —— 控制器：shopId / beginTime 空白</li>
 *   <li>**日期必填** —— dateDay 空白，或既非 yyyy-MM-dd 也非 Unix 秒</li>
 *   <li>**预约未配置** —— 公司无 reservation_setting 或 reservation_mode 为空</li>
 *   <li>**该时段已过期** —— reservation_mode=1 且 now ≥ 预约时刻</li>
 *   <li>**代客预约时,预约项目必填** —— rightsId 为 null/非数字/≤0（仅在 rights_id 与 label_id 键都存在时校验）</li>
 *   <li>**您预约的项目已失效** —— 权益详情查无</li>
 *   <li>**该课程的预约次数已达上限** —— 限次权益已用次数 ≥ total_num</li>
 *   <li>**没有可预约的资源** —— 资源等级/排班/时段匹配不到可用资源（多处分支同文案）</li>
 *   <li>**时段必选** —— beginTime 不符合 H:mm/HH:mm/H:m/HH:m</li>
 *   <li>**您已经预约了{yyyy-MM-dd}的课程,我们建议2次课程间隔至少{N}天** —— limit_days 间隔限制（动态日期与天数）</li>
 *   <li>**该项目一天的预约次数已达上限，不能再预约** —— limit_nums 当日次数限制</li>
 *   <li>**预约失败** —— 资源占用更新失败或 INSERT 影响行数 ≤0</li>
 * </ul>
 *
 * <p>门店详情端口（getShopsDetail）抛出的业务文案同样原样透传到本 422 形态。
 */
@Schema(
		name = "ReservationFrontCreateBizFailEnvelope",
		description = "提交预约业务失败信封（HTTP 200，data.status_code=422）")
public class ReservationFrontCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ReservationFrontCreateBizFailDataDoc data;

	@Schema(name = "ReservationFrontCreateBizFailData")
	public static class ReservationFrontCreateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "门店必选")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}