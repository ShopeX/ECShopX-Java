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

package cn.shopex.ecshopx.orders.service.admin.dto;

import lombok.Data;

/** 运营端评价列表行（Mapper 结果） */
@Data
public class TradeRateListRow {

	private Long rateId;
	private Long companyId;
	private Long itemId;
	private Long goodsId;
	private String orderId;
	private Long userId;
	private String ratePic;
	private Integer ratePicNum;
	private String content;
	private Integer contentLen;
	private Boolean isReply;
	private Boolean disabled;
	private Boolean anonymous;
	private Integer star;
	private Integer created;
	private Integer updated;
	private String unionid;
	private String itemSpecDesc;
	private String orderType;
	private String reviewStatus;
	private String rejectReason;
	private Integer resubmitCount;
	private Boolean isTop;
	private Integer topTime;
	private Long distributorId;
}
